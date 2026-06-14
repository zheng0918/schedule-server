package com.schedule.vo;

import com.schedule.dto.ai.AiConflict;
import com.schedule.dto.ai.AiItem;
import com.schedule.dto.ai.AiRange;

import java.util.List;

/**
 * AI 解析响应 —— {@code POST /api/ai/parse} 的返回。
 *
 * <p>前端拿到后可视化展示、允许用户编辑，再回传到 {@code /api/ai/apply} 落库。
 *
 * @param affectedRange 被影响的日期范围（用于前端日历高亮）
 * @param items 解析出的课表条目列表
 * @param conflicts 检测到的冲突列表（如时间重叠），前端给出告警
 */
public record AiParseVO(AiRange affectedRange, List<AiItem> items, List<AiConflict> conflicts) {
}
