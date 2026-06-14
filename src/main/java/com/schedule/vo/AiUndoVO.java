package com.schedule.vo;

/**
 * AI 撤销响应 —— {@code POST /api/ai/undo} 的返回。
 *
 * @param restoredCount 恢复的课表条数（从 Redis 快照中读回的行数）
 */
public record AiUndoVO(int restoredCount) {
}
