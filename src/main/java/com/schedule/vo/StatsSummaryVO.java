package com.schedule.vo;

import java.math.BigDecimal;

/**
 * 统计摘要 VO —— {@code GET /api/stats/summary} 的返回。
 *
 * <p>所有数据均限定为当前登录用户。weekSessions / monthSessions 含当天，
 * monthDeltaSessions 是与上月同期相比的差值。
 *
 * @param weekSessions 本周（周一到当前日）累计课时数
 * @param monthSessions 本月累计课时数
 * @param monthDeltaSessions 本月相对上月的课时数差值，可为负
 * @param klassCount 当前班级总数
 * @param campusCount 当前校区总数
 * @param monthFee 本月预估应收（按已上课时 × 单价计算）
 */
public record StatsSummaryVO(
    int weekSessions,
    int monthSessions,
    int monthDeltaSessions,
    int klassCount,
    int campusCount,
    BigDecimal monthFee
) {
}
