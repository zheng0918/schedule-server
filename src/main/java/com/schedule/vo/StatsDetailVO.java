package com.schedule.vo;

import java.math.BigDecimal;
import java.util.List;

/**
 * 班级维度的统计明细 —— {@code GET /api/stats/detail} 的返回。
 *
 * @param rows 各班级的统计行
 * @param total 全部班级应收合计
 * @param totalSessions 全部班级课时合计
 */
public record StatsDetailVO(List<Row> rows, BigDecimal total, int totalSessions) {

    /**
     * 单个班级的统计行。
     *
     * @param klassId 班级 ID
     * @param klassName 班级名
     * @param campusName 校区名
     * @param sessions 课时数
     * @param totalMinutes 累计分钟数（PER_HOUR 计费时计算费用用）
     * @param fee 班级应收
     * @param feeMode 计费模式 PER_SESSION / PER_HOUR
     * @param percent 该班级费用占总应收的百分比（0-100 整数）
     */
    public record Row(
        long klassId,
        String klassName,
        String campusName,
        int sessions,
        BigDecimal totalMinutes,
        BigDecimal fee,
        String feeMode,
        int percent
    ) {
    }
}
