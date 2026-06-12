package com.schedule.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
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
import org.springframework.data.redis.RedisConnectionFailureException;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
@RequiredArgsConstructor
public class AiServiceImpl extends ServiceImpl<ScheduleMapper, Schedule> implements AiService {

    private final ScheduleService scheduleService;
    private final CampusMapper campusMapper;
    private final KlassMapper klassMapper;
    private final StringRedisTemplate redis;
    private final ObjectMapper objectMapper;

    /**
     * TODO: 当前 parse() 仅为占位 demo —— 通过中文关键字匹配（"下午"、"周三"、"春熙" 等）伪造识别结果，
     *       未真正调用 DeepSeek。需替换为以下流程：
     *       1) 用 RestClient + ai.deepseek.* 配置发起 chat completions 调用；
     *       2) 将 text 与已有 campus/klass 上下文一起作为 prompt；
     *       3) 解析模型 JSON，校验后返回 AiParseVO；
     *       4) 限流 / 重试 / 超时遵循 ai.deepseek.max-retries / timeout-ms。
     */
    @Override
    public AiParseVO parse(long userId, String text) {
        LocalDate date = nextWeekday(text);
        LocalTime start = text.contains("下午") ? LocalTime.of(13, 30) : LocalTime.of(9, 0);
        LocalTime end = start.plusMinutes(90);
        String campusName = text.contains("春熙") ? "春熙校区" : text.contains("老校区") ? "老校区" : "默认校区";
        String klassName = extractKlass(text).orElse("默认班级");
        AiEntity campus = existingCampus(userId, campusName).orElse(
            new AiEntity("NEW", null, campusName, null, null, null, null, null, null));
        AiEntity klass = existingKlass(userId, klassName).orElse(
            new AiEntity("NEW", null, klassName, campus.id(), "PER_SESSION", new BigDecimal("200"), null, null, "purple"));
        AiItem item = new AiItem(date, start, end, klass, campus, text);
        return new AiParseVO(new AiRange(date, date), List.of(item), List.of());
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
            return new AiUndoVO(snapshot.rows().size());
        } catch (JsonProcessingException | RedisConnectionFailureException e) {
            throw new BizException(ErrorCode.SNAPSHOT_EXPIRED);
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
        } catch (JsonProcessingException | RedisConnectionFailureException ignored) {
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

    private LocalDate nextWeekday(String text) {
        DayOfWeek target = text.contains("周三") || text.contains("星期三") ? DayOfWeek.WEDNESDAY
            : text.contains("周五") || text.contains("星期五") ? DayOfWeek.FRIDAY
            : DayOfWeek.MONDAY;
        LocalDate date = LocalDate.now().plusDays(1);
        while (date.getDayOfWeek() != target) {
            date = date.plusDays(1);
        }
        if (text.contains("下周")) {
            date = date.plusWeeks(1);
        }
        return date;
    }

    private Optional<String> extractKlass(String text) {
        Matcher matcher = Pattern.compile("([\\u4e00-\\u9fa5A-Za-z0-9]+班)").matcher(text);
        return matcher.find() ? Optional.of(matcher.group(1)) : Optional.empty();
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
