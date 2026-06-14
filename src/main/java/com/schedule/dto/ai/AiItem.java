package com.schedule.dto.ai;

import java.time.LocalDate;
import java.time.LocalTime;

/**
 * AI 解析结果中的一节课。前端可逐条编辑后回传 apply。
 *
 * @param courseDate 上课日期
 * @param startTime 开始时间
 * @param endTime 结束时间，必须晚于 startTime
 * @param klass 班级实体引用（EXISTING / NEW）
 * @param campus 校区实体引用（EXISTING / NEW）
 * @param note 备注（可选）
 */
public record AiItem(
    LocalDate courseDate,
    LocalTime startTime,
    LocalTime endTime,
    AiEntity klass,
    AiEntity campus,
    String note
) {
}
