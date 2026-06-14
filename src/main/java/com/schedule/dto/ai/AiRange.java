package com.schedule.dto.ai;

import java.time.LocalDate;

/**
 * AI 解析结果中的日期范围，用于前端预览"会影响 X 到 Y 这段时间的课表"。
 *
 * @param start 起始日期（含）
 * @param end 结束日期（含）
 */
public record AiRange(LocalDate start, LocalDate end) {
}
