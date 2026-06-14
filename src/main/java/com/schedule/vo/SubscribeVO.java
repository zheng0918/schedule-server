package com.schedule.vo;

/**
 * 订阅配额响应 VO —— {@code POST /api/notify/subscribe} 的返回。
 *
 * @param templateId 模板 ID（回显请求值）
 * @param quota 当前剩余可发条数（累加之后的最终值）
 */
public record SubscribeVO(String templateId, int quota) {
}
