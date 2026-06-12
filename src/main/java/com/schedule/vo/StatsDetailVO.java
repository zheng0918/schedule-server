package com.schedule.vo;

import java.math.BigDecimal;
import java.util.List;

public record StatsDetailVO(List<Row> rows, BigDecimal total, int totalSessions) {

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
