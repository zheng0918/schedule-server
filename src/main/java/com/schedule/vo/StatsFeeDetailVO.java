package com.schedule.vo;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public record StatsFeeDetailVO(List<Row> rows, BigDecimal total) {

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
