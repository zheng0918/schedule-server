package com.schedule.vo;

import java.time.LocalDate;
import java.time.LocalTime;

/**
 * 课表响应 VO —— 日历视图 / 详情都用这个结构。一次性带上班级 + 校区名 + 颜色，前端直接渲染。
 *
 * @param id 课表 ID
 * @param courseDate 上课日期
 * @param startTime 开始时间
 * @param endTime 结束时间
 * @param klassId 所属班级 ID
 * @param klassName 所属班级名
 * @param campusId 所属校区 ID
 * @param campusName 所属校区名
 * @param colorTag 颜色标签（前端日历色块）
 * @param note 备注
 * @param source MANUAL / AI
 */
public record ScheduleVO(
    long id,
    LocalDate courseDate,
    LocalTime startTime,
    LocalTime endTime,
    long klassId,
    String klassName,
    long campusId,
    String campusName,
    String colorTag,
    String note,
    String source
) {
}
