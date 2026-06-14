package com.schedule.vo;

/**
 * AI 应用响应 —— {@code POST /api/ai/apply} 的返回。
 *
 * @param snapshotId 本次操作前的课表快照 ID（保存在 Redis，7 天有效，用于撤销）
 * @param insertedCount 实际新增的课表条数
 * @param deletedCount 因 apply 流程被删除的条数（当前实现固定为 0，预留扩展）
 */
public record AiApplyVO(String snapshotId, int insertedCount, int deletedCount) {
}
