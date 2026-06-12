package com.schedule.vo;

import java.time.LocalDate;
import java.time.LocalTime;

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
