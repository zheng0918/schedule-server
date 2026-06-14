package com.schedule.dto.ai;

/**
 * AI 解析结果中的冲突描述（如两节课时间重叠）。
 *
 * @param indexA 冲突 items 列表中的第一个下标
 * @param indexB 冲突 items 列表中的第二个下标
 * @param message 冲突描述，给前端直接展示
 */
public record AiConflict(int indexA, int indexB, String message) {
}
