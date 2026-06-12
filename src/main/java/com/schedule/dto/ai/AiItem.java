package com.schedule.dto.ai;

import java.time.LocalDate;
import java.time.LocalTime;

public record AiItem(
    LocalDate courseDate,
    LocalTime startTime,
    LocalTime endTime,
    AiEntity klass,
    AiEntity campus,
    String note
) {
}
