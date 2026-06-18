package com.schedule.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.schedule.common.client.DeepSeekApiClient;
import com.schedule.common.enums.ErrorCode;
import com.schedule.common.exception.BizException;
import com.schedule.dto.AiApplyRequest;
import com.schedule.dto.ScheduleRequest;
import com.schedule.dto.ai.AiEntity;
import com.schedule.dto.ai.AiItem;
import com.schedule.dto.ai.AiRange;
import com.schedule.entity.Campus;
import com.schedule.entity.Klass;
import com.schedule.entity.Schedule;
import com.schedule.mapper.CampusMapper;
import com.schedule.mapper.KlassMapper;
import com.schedule.mapper.ScheduleMapper;
import com.schedule.service.AiService;
import com.schedule.service.ScheduleService;
import com.schedule.vo.AiApplyVO;
import com.schedule.vo.AiParseVO;
import com.schedule.vo.AiUndoVO;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.redis.RedisConnectionFailureException;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AiServiceImpl extends ServiceImpl<ScheduleMapper, Schedule> implements AiService {

    private static final Logger log = LoggerFactory.getLogger(AiServiceImpl.class);

    private static final String SYSTEM_PROMPT = """
        你是一个课表解析助手，从教师口述/文字中识别课程安排，返回严格 JSON。
        必须返回以下结构（字段缺失或类型错误都视为失败）：
        {
          "affectedRange": {"start": "yyyy-MM-dd", "end": "yyyy-MM-dd"},
          "items": [
            {
              "courseDate": "yyyy-MM-dd",
              "startTime": "HH:mm",
              "endTime": "HH:mm",
              "klassName": "string",
              "campusName": "string",
              "feeMode": "PER_SESSION 或 PER_HOUR",
              "feeAmount": 数字,
              "colorTag": "purple/blue/orange/green/red 之一",
              "address": "新校区地址或 null",
              "remark": "新校区备注或 null",
              "note": "课程备注或 null"
            }
          ]
        }
        约束：
        - 只输出 JSON 本身，不要任何额外文字或 markdown。
        - 时间使用 24 小时制，HH:mm。endTime 必须晚于 startTime。
        - 日期必须为绝对日期。若用户说"明天/下周三"等，使用提供的"今日日期"计算。
        - 如果用户没说校区/班级，使用已有列表中的第一个；列表为空才允许新建。
        - 班级名应尽量复用已有列表；只有用户明确提到新班级才用新名称。
        """;

    private final ScheduleService scheduleService;
    private final CampusMapper campusMapper;
    private final KlassMapper klassMapper;
    private final StringRedisTemplate redis;
    private final ObjectMapper objectMapper;
    private final DeepSeekApiClient deepSeek;

    @Override
    public AiParseVO parse(long userId, String text) {
        if (text == null || text.isBlank()) {
            throw new BizException(ErrorCode.BAD_REQUEST, "解析文本不能为空");
        }
        // 只记录文本长度，不记录原始口述内容（可能含学员姓名等个人信息）。
        log.info("ai parse 开始 userId={} textLen={}", userId, text.length());
        List<Campus> campuses = campusMapper.selectList(Wrappers.<Campus>lambdaQuery()
            .eq(Campus::getUserId, userId));
        List<Klass> klasses = klassMapper.selectList(Wrappers.<Klass>lambdaQuery()
            .eq(Klass::getUserId, userId));

        String userPrompt = buildUserPrompt(text, campuses, klasses);
        JsonNode parsed = deepSeek.chatJson(SYSTEM_PROMPT, userPrompt);

        AiRange range = parseRange(parsed.path("affectedRange"));
        List<AiItem> items = new ArrayList<>();
        Map<String, Campus> campusByName = new HashMap<>();
        for (Campus c : campuses) {
            campusByName.put(c.getName(), c);
        }
        Map<String, Klass> klassByName = new HashMap<>();
        for (Klass k : klasses) {
            klassByName.put(k.getName(), k);
        }

        for (JsonNode itemNode : parsed.path("items")) {
            AiItem item = parseItem(itemNode, campusByName, klassByName);
            if (item != null) {
                items.add(item);
            }
        }
        if (items.isEmpty()) {
            log.error("ai parse 未识别到有效课程 userId={}", userId);
            throw new BizException(ErrorCode.BAD_REQUEST, "未识别到有效课程");
        }
        log.info("ai parse 成功 userId={} itemCount={}", userId, items.size());
        return new AiParseVO(range, items, List.of());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public AiApplyVO apply(long userId, AiApplyRequest request) {
        String snapshotId = saveSnapshot(userId);
        int inserted = 0;
        for (AiItem item : request.items()) {
            long campusId = resolveCampus(userId, item.campus());
            long klassId = resolveKlass(userId, item.klass(), campusId);
            ScheduleRequest schedule = new ScheduleRequest();
            schedule.setKlassId(klassId);
            schedule.setCourseDate(item.courseDate());
            schedule.setStartTime(item.startTime());
            schedule.setEndTime(item.endTime());
            schedule.setNote(item.note());
            scheduleService.createAi(userId, schedule);
            inserted++;
        }
        log.info("ai apply 完成 userId={} inserted={} snapshotId={}", userId, inserted, snapshotId);
        return new AiApplyVO(snapshotId, inserted, 0);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public AiUndoVO undo(long userId) {
        String key = "ai:snapshot:" + userId;
        try {
            String json = redis.opsForValue().get(key);
            if (json == null) {
                throw new BizException(ErrorCode.SNAPSHOT_EXPIRED);
            }
            Snapshot snapshot = objectMapper.readValue(json, Snapshot.class);
            remove(Wrappers.<Schedule>lambdaQuery().eq(Schedule::getUserId, userId));
            List<Schedule> restored = new ArrayList<>(snapshot.rows().size());
            for (SnapshotRow row : snapshot.rows()) {
                Schedule s = new Schedule();
                s.setUserId(userId);
                s.setKlassId(row.klassId());
                s.setCourseDate(row.courseDate());
                s.setStartTime(row.startTime());
                s.setEndTime(row.endTime());
                s.setNote(row.note());
                s.setSource(row.source());
                restored.add(s);
            }
            if (!restored.isEmpty()) {
                saveBatch(restored);
            }
            redis.delete(key);
            log.info("ai undo 完成 userId={} restored={}", userId, snapshot.rows().size());
            return new AiUndoVO(snapshot.rows().size());
        } catch (JsonProcessingException | RedisConnectionFailureException e) {
            // 快照解析失败或 Redis 不可用：统一按"快照已过期"处理，避免把内部异常透传前端。
            log.error("ai undo 失败 userId={}", userId, e);
            throw new BizException(ErrorCode.SNAPSHOT_EXPIRED);
        }
    }

    private String buildUserPrompt(String text, List<Campus> campuses, List<Klass> klasses) {
        StringBuilder sb = new StringBuilder();
        sb.append("今日日期：").append(LocalDate.now()).append('\n');
        sb.append("已有校区：");
        if (campuses.isEmpty()) {
            sb.append("（暂无，可新建）");
        } else {
            for (Campus c : campuses) {
                sb.append('[').append(c.getName()).append(']');
            }
        }
        sb.append('\n').append("已有班级：");
        if (klasses.isEmpty()) {
            sb.append("（暂无，可新建）");
        } else {
            for (Klass k : klasses) {
                sb.append('[').append(k.getName())
                    .append("，计费=").append(k.getFeeMode())
                    .append('/').append(k.getFeeAmount())
                    .append(']');
            }
        }
        sb.append('\n').append("用户文本：").append(text);
        return sb.toString();
    }

    private AiRange parseRange(JsonNode node) {
        LocalDate start = parseDate(node.path("start").asText(null));
        LocalDate end = parseDate(node.path("end").asText(null));
        if (start == null || end == null) {
            LocalDate today = LocalDate.now();
            return new AiRange(today, today);
        }
        return new AiRange(start, end);
    }

    private AiItem parseItem(JsonNode node,
                             Map<String, Campus> campusByName,
                             Map<String, Klass> klassByName) {
        LocalDate courseDate = parseDate(node.path("courseDate").asText(null));
        LocalTime startTime = parseTime(node.path("startTime").asText(null));
        LocalTime endTime = parseTime(node.path("endTime").asText(null));
        if (courseDate == null || startTime == null || endTime == null || !endTime.isAfter(startTime)) {
            return null;
        }
        String campusName = trimToNull(node.path("campusName").asText(null));
        String klassName = trimToNull(node.path("klassName").asText(null));
        if (campusName == null || klassName == null) {
            return null;
        }

        AiEntity campusEntity;
        Campus existCampus = campusByName.get(campusName);
        if (existCampus != null) {
            campusEntity = new AiEntity("EXISTING", existCampus.getId(), existCampus.getName(),
                null, null, null, existCampus.getAddress(), existCampus.getRemark(), null);
        } else {
            String address = trimToNull(node.path("address").asText(null));
            String remark = trimToNull(node.path("remark").asText(null));
            campusEntity = new AiEntity("NEW", null, campusName,
                null, null, null, address, remark, null);
        }

        AiEntity klassEntity;
        Klass existKlass = klassByName.get(klassName);
        if (existKlass != null) {
            klassEntity = new AiEntity("EXISTING", existKlass.getId(), existKlass.getName(),
                existKlass.getCampusId(), existKlass.getFeeMode(), existKlass.getFeeAmount(),
                null, null, existKlass.getColorTag());
        } else {
            String feeMode = upperOrDefault(node.path("feeMode").asText(null), "PER_SESSION");
            BigDecimal feeAmount = parseDecimal(node.path("feeAmount"), new BigDecimal("200"));
            String colorTag = trimToNull(node.path("colorTag").asText(null));
            klassEntity = new AiEntity("NEW", null, klassName,
                campusEntity.id(), feeMode, feeAmount,
                null, null, colorTag == null ? "purple" : colorTag);
        }

        String note = trimToNull(node.path("note").asText(null));
        return new AiItem(courseDate, startTime, endTime, klassEntity, campusEntity, note);
    }

    private LocalDate parseDate(String s) {
        if (s == null || s.isBlank()) {
            return null;
        }
        try {
            return LocalDate.parse(s);
        } catch (Exception e) {
            // AI 返回的日期格式非法属解析失败，按 null 容错；按项目策略记 ERROR 便于排查模型输出。
            log.error("ai parseDate 失败 raw={}", s, e);
            return null;
        }
    }

    private LocalTime parseTime(String s) {
        if (s == null || s.isBlank()) {
            return null;
        }
        try {
            return LocalTime.parse(s.length() == 5 ? s : s.substring(0, 5));
        } catch (Exception e) {
            // AI 返回的时间格式非法属解析失败，按 null 容错；按项目策略记 ERROR 便于排查模型输出。
            log.error("ai parseTime 失败 raw={}", s, e);
            return null;
        }
    }

    private String trimToNull(String s) {
        if (s == null) {
            return null;
        }
        String t = s.trim();
        return t.isEmpty() || "null".equalsIgnoreCase(t) ? null : t;
    }

    private String upperOrDefault(String s, String fallback) {
        if (s == null || s.isBlank()) {
            return fallback;
        }
        return s.trim().toUpperCase(Locale.ROOT);
    }

    private BigDecimal parseDecimal(JsonNode node, BigDecimal fallback) {
        if (node == null || node.isMissingNode() || node.isNull()) {
            return fallback;
        }
        if (node.isNumber()) {
            return new BigDecimal(node.asText());
        }
        try {
            return new BigDecimal(node.asText());
        } catch (Exception e) {
            // AI 返回的金额非数字属解析失败，回落默认值；按项目策略记 ERROR 便于排查模型输出。
            log.error("ai parseDecimal 失败 raw={}", node.asText(), e);
            return fallback;
        }
    }

    private String saveSnapshot(long userId) {
        List<Schedule> schedules = list(Wrappers.<Schedule>lambdaQuery().eq(Schedule::getUserId, userId));
        List<SnapshotRow> rows = schedules.stream()
            .map(s -> new SnapshotRow(s.getKlassId(), s.getCourseDate(), s.getStartTime(), s.getEndTime(), s.getNote(), s.getSource()))
            .toList();
        String snapshotId = UUID.randomUUID().toString();
        try {
            redis.opsForValue().set("ai:snapshot:" + userId,
                objectMapper.writeValueAsString(new Snapshot(snapshotId, rows)),
                Duration.ofDays(7));
        } catch (JsonProcessingException | RedisConnectionFailureException e) {
            // 快照写入失败（序列化异常或 Redis 不可用）：本次 apply 的 undo 将不可用，记 ERROR 便于排障。
            log.error("ai saveSnapshot 失败，本次 undo 将不可用 userId={}", userId, e);
        }
        return snapshotId;
    }

    private long resolveCampus(long userId, AiEntity entity) {
        if (entity.id() != null) {
            return entity.id();
        }
        return existingCampus(userId, entity.name()).map(AiEntity::id).orElseGet(() -> {
            Campus campus = new Campus();
            campus.setUserId(userId);
            campus.setName(entity.name());
            campus.setAddress(entity.address());
            campus.setRemark(entity.remark());
            campusMapper.insert(campus);
            return campus.getId();
        });
    }

    private long resolveKlass(long userId, AiEntity entity, long campusId) {
        if (entity.id() != null) {
            return entity.id();
        }
        return existingKlass(userId, entity.name()).map(AiEntity::id).orElseGet(() -> {
            Klass klass = new Klass();
            klass.setUserId(userId);
            klass.setCampusId(campusId);
            klass.setName(entity.name());
            klass.setFeeMode(entity.feeMode() == null ? "PER_SESSION" : entity.feeMode());
            klass.setFeeAmount(entity.feeAmount() == null ? new BigDecimal("200") : entity.feeAmount());
            klass.setColorTag(entity.colorTag());
            klassMapper.insert(klass);
            return klass.getId();
        });
    }

    private Optional<AiEntity> existingCampus(long userId, String name) {
        Campus campus = campusMapper.selectOne(Wrappers.<Campus>lambdaQuery()
            .eq(Campus::getUserId, userId)
            .eq(Campus::getName, name)
            .last("LIMIT 1"));
        if (campus == null) {
            return Optional.empty();
        }
        return Optional.of(new AiEntity("EXISTING", campus.getId(), campus.getName(),
            null, null, null, campus.getAddress(), campus.getRemark(), null));
    }

    private Optional<AiEntity> existingKlass(long userId, String name) {
        Klass klass = klassMapper.selectOne(Wrappers.<Klass>lambdaQuery()
            .eq(Klass::getUserId, userId)
            .eq(Klass::getName, name)
            .last("LIMIT 1"));
        if (klass == null) {
            return Optional.empty();
        }
        return Optional.of(new AiEntity("EXISTING", klass.getId(), klass.getName(),
            klass.getCampusId(), klass.getFeeMode(), klass.getFeeAmount(),
            null, null, klass.getColorTag()));
    }

    public record Snapshot(String id, List<SnapshotRow> rows) {
    }

    public record SnapshotRow(
        long klassId,
        LocalDate courseDate,
        LocalTime startTime,
        LocalTime endTime,
        String note,
        String source
    ) {
    }
}
