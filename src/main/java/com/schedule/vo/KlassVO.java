package com.schedule.vo;

import java.math.BigDecimal;

public record KlassVO(
    long id,
    String name,
    long campusId,
    String campusName,
    String feeMode,
    BigDecimal feeAmount,
    String colorTag
) {
}
