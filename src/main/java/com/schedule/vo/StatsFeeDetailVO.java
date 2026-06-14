package com.schedule.vo;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

/**
 * 单次课的收费明细 —— {@code GET /api/stats/fee-detail} 的返回。
 *
 * @param rows 每节课的明细行
 * @param total 范围内总应收
 */
public record StatsFeeDetailVO(List<Row> rows, BigDecimal total) {

    /**
     * 每节课的收费明细。
     *
     * @param scheduleId 课表 ID
     * @param courseDate 上课日期
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @param klassId 班级 ID
     * @param klassName 班级名
     * @param campusId 校区 ID
     * @param campusName 校区名
     * @param fee 本节课应收金额
     * @param feeMode 计费模式（前端可显示"次/小时"）
     */
    public record Row(
        long scheduleId,
        LocalDate courseDate,
        LocalTime startTime,
        LocalTime endTime,
        long klassId,
        String klassName,
        long campusId,
        String campusName,
        BigDecimal fee,
        String feeMode
    ) {
    }
}
