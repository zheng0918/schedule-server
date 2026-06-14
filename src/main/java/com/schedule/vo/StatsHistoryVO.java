package com.schedule.vo;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

/**
 * 历史课表 VO —— {@code GET /api/stats/history} 的返回。
 *
 * @param rows 历史课表行（按日期倒序）
 */
public record StatsHistoryVO(List<Row> rows) {

    /**
     * 单次历史课表行。
     *
     * @param scheduleId 课表 ID
     * @param courseDate 上课日期
     * @param weekLabel 周次标签（如"本周"/"上周"/"3 周前"，由 Service 计算后下发）
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @param klassId 班级 ID
     * @param klassName 班级名
     * @param campusId 校区 ID
     * @param campusName 校区名
     * @param status 状态文案（DONE/ONGOING/UPCOMING 等，前端按显示需要展示）
     */
    public record Row(
        long scheduleId,
        LocalDate courseDate,
        String weekLabel,
        LocalTime startTime,
        LocalTime endTime,
        long klassId,
        String klassName,
        long campusId,
        String campusName,
        String status
    ) {
    }
}
