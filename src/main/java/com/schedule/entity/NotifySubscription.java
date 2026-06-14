package com.schedule.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 微信订阅消息配额实体 —— 对应表 {@code notify_subscription}。
 *
 * <p>微信小程序"一次性订阅"机制：用户每次同意才能收到一次推送。
 * 前端调用 {@code wx.requestSubscribeMessage} 拿到用户同意后，
 * 调 {@code POST /api/notify/subscribe} 把 quota 累加进来。
 *
 * <p>{@code NotifyServiceImpl.scanAndSend} 每晚 20:00 扫描"明天有课"的用户，
 * 命中即调微信 subscribeMessage.send，成功后 quota-1；
 * 错误码 43101/40037/41030 直接清 0 避免反复重试。
 *
 * <p>表上 {@code uk_notify_user_template = UNIQUE(user_id, template_id)}：
 * 同一用户同一模板只有一行，余额累加而非新增行。
 */
@Data
@TableName("notify_subscription")
public class NotifySubscription {

    /** 主键，BIGSERIAL 自增。 */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /** 所属用户 ID，外键 {@code app_user.id}。 */
    @TableField("user_id")
    private Long userId;

    /** 微信订阅消息模板 ID，对应小程序后台"我的模板"。 */
    @TableField("template_id")
    private String templateId;

    /** 剩余可发条数。每发一次成功 -1；用户拒收 / 模板失效会被强制清 0。 */
    private Integer quota;

    /** 创建时间（数据库 NOW() 默认值）。 */
    @TableField("created_at")
    private LocalDateTime createdAt;

    /** 更新时间（upsert 时由 SQL 主动 SET）。 */
    @TableField("updated_at")
    private LocalDateTime updatedAt;
}
