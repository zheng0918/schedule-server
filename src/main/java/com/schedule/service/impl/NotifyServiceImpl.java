package com.schedule.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.schedule.common.client.WxApiClient;
import com.schedule.config.NotifyProperties;
import com.schedule.dto.SubscribeRequest;
import com.schedule.entity.NotifySubscription;
import com.schedule.mapper.NotifySubscriptionMapper;
import com.schedule.service.NotifyService;
import com.schedule.vo.SubscribeVO;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class NotifyServiceImpl
    extends ServiceImpl<NotifySubscriptionMapper, NotifySubscription>
    implements NotifyService {

    private static final Logger log = LoggerFactory.getLogger(NotifyServiceImpl.class);

    /** 微信 thing.DATA 字段最大长度 20（中文按 1 字符计）。 */
    private static final int THING_MAX_LEN = 20;

    private static final DateTimeFormatter DATE_TIME_FMT =
        DateTimeFormatter.ofPattern("yyyy年MM月dd日 HH:mm");

    private final WxApiClient wxApi;
    private final NotifyProperties notifyCfg;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public SubscribeVO subscribe(long userId, SubscribeRequest request) {
        baseMapper.upsertQuota(userId, request.getTemplateId(), request.getQuota());
        NotifySubscription row = getOne(Wrappers.<NotifySubscription>lambdaQuery()
            .eq(NotifySubscription::getUserId, userId)
            .eq(NotifySubscription::getTemplateId, request.getTemplateId()), false);
        int quota = row == null || row.getQuota() == null ? 0 : row.getQuota();
        log.info("notify subscribe userId={} quota={}", userId, quota);
        return new SubscribeVO(request.getTemplateId(), quota);
    }

    /**
     * 每天 20:00 扫描明天有课的用户：
     *   1) 取每用户次日最早一节课；
     *   2) 若该用户对配置中的提醒模板有剩余 quota，调用 subscribeMessage.send；
     *   3) 成功后 quota-1；
     *   4) 用户取消订阅 / 模板失效则把 quota 置 0，避免反复重试。
     *
     * cron 字段：sec min hour day month dayOfWeek
     */
    @Scheduled(cron = "${notify.reminder.cron:0 0 20 * * *}")
    public void scanAndSend() {
        String templateId = notifyCfg.getTemplateId();
        if (templateId == null || templateId.isBlank()) {
            log.error("notify.reminder.template-id 未配置，跳过订阅消息扫描");
            return;
        }
        LocalDate target = LocalDate.now().plusDays(1);
        List<NotifySubscriptionMapper.ReminderRow> rows = baseMapper.selectRemindersFor(templateId, target);
        if (rows.isEmpty()) {
            log.info("notify scan: 目标日期 {} 无待发提醒", target);
            return;
        }
        log.info("notify scan: 目标日期 {} 待发提醒 {} 条", target, rows.size());

        int sent = 0;
        int failed = 0;
        for (NotifySubscriptionMapper.ReminderRow row : rows) {
            try {
                if (sendOne(row, templateId)) {
                    sent++;
                } else {
                    failed++;
                }
            } catch (Exception e) {
                failed++;
                log.error("notify send failed userId={}", row.userId(), e);
            }
        }
        log.info("notify scan 完成: 目标日期 {} 共 {} 条，成功 {}，失败 {}", target, rows.size(), sent, failed);
    }

    /** 发送单条提醒；成功返回 true，微信侧失败返回 false。 */
    private boolean sendOne(NotifySubscriptionMapper.ReminderRow row, String templateId) {
        Map<String, Object> data = buildTemplateData(row);
        WxApiClient.SendResult result = wxApi.sendSubscribeMessage(
            row.openid(), templateId, notifyCfg.getPage(), data);
        if (result.success()) {
            lambdaUpdate()
                .eq(NotifySubscription::getId, row.subscriptionId())
                .gt(NotifySubscription::getQuota, 0)
                .setSql("quota = quota - 1")
                .update();
            // 不记录 openid 明文，仅记录 userId 与 quota 变化。
            log.info("notify sent: user={} quota={}->{}",
                row.userId(), row.quota(), row.quota() - 1);
            return true;
        }
        // 43101 用户拒收 / 40037 模板不存在 / 41030 page 非法 → 把 quota 清零避免反复重试。
        if (result.errcode() == 43101 || result.errcode() == 40037 || result.errcode() == 41030) {
            lambdaUpdate()
                .eq(NotifySubscription::getId, row.subscriptionId())
                .set(NotifySubscription::getQuota, 0)
                .update();
            log.error("notify zero quota: user={} errcode={} errmsg={}",
                row.userId(), result.errcode(), result.errmsg());
        } else {
            log.error("notify send transient error: user={} errcode={} errmsg={}",
                row.userId(), result.errcode(), result.errmsg());
        }
        return false;
    }

    private Map<String, Object> buildTemplateData(NotifySubscriptionMapper.ReminderRow row) {
        String time = formatScheduleTime(row.courseDate(), row.startTime());
        String klass = clip(row.klassName());
        String place = clip(buildPlace(row.campusName(), row.campusAddress()));
        String content = clip(buildContent(row));

        Map<String, Object> data = new LinkedHashMap<>();
        data.put("date4", Map.of("value", time));
        data.put("thing1", Map.of("value", klass));
        data.put("thing10", Map.of("value", place));
        data.put("thing2", Map.of("value", content));
        return data;
    }

    private String formatScheduleTime(LocalDate date, LocalTime start) {
        return date.atTime(start).format(DATE_TIME_FMT);
    }

    private String buildPlace(String campusName, String campusAddress) {
        // 优先校区名，地址过长会被截断；地址为空则只展示校区名。
        if (campusAddress == null || campusAddress.isBlank()) {
            return campusName == null ? "未设置" : campusName;
        }
        return campusName + "·" + campusAddress;
    }

    private String buildContent(NotifySubscriptionMapper.ReminderRow row) {
        String tpl = notifyCfg.getContentTemplate();
        if (tpl == null || tpl.isBlank()) {
            tpl = "明日 {time} 在 {campus} 有 {klass} 的课";
        }
        String time = row.startTime() == null ? "" : row.startTime().toString();
        String campus = row.campusName() == null ? "" : row.campusName();
        String klass = row.klassName() == null ? "" : row.klassName();
        String filled = tpl.replace("{time}", time)
            .replace("{campus}", campus)
            .replace("{klass}", klass);
        if (row.note() != null && !row.note().isBlank()) {
            filled = filled + "（" + row.note() + "）";
        }
        return filled;
    }

    private String clip(String s) {
        if (s == null) {
            return "";
        }
        return s.length() <= THING_MAX_LEN ? s : s.substring(0, THING_MAX_LEN);
    }
}
