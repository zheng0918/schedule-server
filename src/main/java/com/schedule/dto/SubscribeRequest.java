package com.schedule.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 订阅消息配额累加请求体 —— 对应 {@code POST /api/notify/subscribe}。
 *
 * <p>前端 {@code wx.requestSubscribeMessage} 拿到用户同意后调用本接口，
 * 把同意次数累加到 notify_subscription.quota。
 */
@Data
public class SubscribeRequest {

    /** 微信订阅消息模板 ID，必填（与 yml {@code notify.reminder.template-id} 对应）。 */
    @NotBlank
    private String templateId;

    /** 本次新增的可发条数，默认 1，至少 1。 */
    @Min(1)
    private int quota = 1;
}
