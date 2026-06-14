package com.schedule.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.schedule.entity.NotifySubscription;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

/**
 * {@link NotifySubscription} 订阅消息配额 Mapper。
 *
 * <p>除常规 CRUD 外，包含两个业务专用 SQL：
 * <ul>
 *   <li>{@link #upsertQuota}：累加 quota 的 upsert，避免业务层先查后写的竞态。</li>
 *   <li>{@link #selectRemindersFor}：扫描"目标日期当天每位用户的首节课 + 该用户的订阅配额"，
 *       用于夜间订阅消息任务。</li>
 * </ul>
 */
@Mapper
public interface NotifySubscriptionMapper extends BaseMapper<NotifySubscription> {

    /**
     * 累加订阅配额（PostgreSQL upsert）。
     * 命中唯一键 {@code uk_notify_user_template} 时把 quota 累加而不是覆盖；同时刷新 updated_at。
     *
     * @param userId 用户 ID
     * @param templateId 微信订阅消息模板 ID
     * @param quota 本次新增的可发条数
     * @return 受影响行数（PG 在 upsert 时返回 1）
     */
    @Update("""
        INSERT INTO notify_subscription(user_id, template_id, quota)
        VALUES (#{userId}, #{templateId}, #{quota})
        ON CONFLICT (user_id, template_id)
        DO UPDATE SET quota = notify_subscription.quota + EXCLUDED.quota, updated_at = NOW()
        """)
    int upsertQuota(@Param("userId") long userId,
                    @Param("templateId") String templateId,
                    @Param("quota") int quota);

    /**
     * 按指定日期扫描"每位用户的首节课 + 其订阅配额"，配合订阅消息发送任务使用。
     *
     * <p>使用 PostgreSQL 的 {@code DISTINCT ON (s.user_id)}：在 ORDER BY 中先按
     * {@code start_time, id} 排序，让每个 user_id 仅保留最早开课的那条记录。
     *
     * @param templateId 模板 ID（与 {@code notify.reminder.template-id} 对应）
     * @param courseDate 目标日期（一般是"明天"）
     * @return 待发送提醒列表；为空表示无人需要提醒
     */
    @Select("""
        SELECT DISTINCT ON (s.user_id)
               ns.id        AS subscriptionId,
               ns.quota     AS quota,
               s.user_id    AS userId,
               u.openid     AS openid,
               s.course_date AS courseDate,
               s.start_time AS startTime,
               s.end_time   AS endTime,
               k.name       AS klassName,
               c.name       AS campusName,
               c.address    AS campusAddress,
               s.note       AS note
        FROM schedule s
        JOIN app_user u ON u.id = s.user_id
        JOIN klass k    ON k.id = s.klass_id
        JOIN campus c   ON c.id = k.campus_id
        JOIN notify_subscription ns
             ON ns.user_id = s.user_id AND ns.template_id = #{templateId}
        WHERE s.course_date = #{courseDate} AND ns.quota > 0
        ORDER BY s.user_id, s.start_time, s.id
        """)
    List<ReminderRow> selectRemindersFor(@Param("templateId") String templateId,
                                         @Param("courseDate") LocalDate courseDate);

    /**
     * 订阅扫描的结果行：包含微信 openid（发送目标）+ 课程信息（模板字段值）+ 当前配额。
     */
    record ReminderRow(
        long subscriptionId,
        int quota,
        long userId,
        String openid,
        LocalDate courseDate,
        LocalTime startTime,
        LocalTime endTime,
        String klassName,
        String campusName,
        String campusAddress,
        String note
    ) {}
}
