package com.schedule.vo;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public record StatsHistoryVO(List<Row> rows) {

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
