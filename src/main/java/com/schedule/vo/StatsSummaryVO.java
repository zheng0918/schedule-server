package com.schedule.vo;

import java.math.BigDecimal;

public record StatsSummaryVO(
    int weekSessions,
    int monthSessions,
    int monthDeltaSessions,
    int klassCount,
    int campusCount,
    BigDecimal monthFee
) {
}
