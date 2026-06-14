package com.schedule.dto;

import com.schedule.dto.ai.AiItem;
import com.schedule.dto.ai.AiRange;

import java.util.List;

/**
 * AI 应用请求体 —— 对应 {@code POST /api/ai/apply}。
 *
 * <p>前端把 parse 返回的解析结果（用户可能编辑过）回传，后端把它们落到 schedule 表。
 * Service 在落库前会保存一份当前用户的课表快照到 Redis，供 {@code /api/ai/undo} 回滚。
 *
 * @param affectedRange 被影响的日期范围（前端可视化用）
 * @param items 待落库的课表条目；其中 klass/campus 的 NEW 状态会触发实体新建
 */
public record AiApplyRequest(AiRange affectedRange, List<AiItem> items) {
}
