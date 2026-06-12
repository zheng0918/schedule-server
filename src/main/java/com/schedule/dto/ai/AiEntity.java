package com.schedule.dto.ai;

import java.math.BigDecimal;

public record AiEntity(
    String status,
    Long id,
    String name,
    Long campusId,
    String feeMode,
    BigDecimal feeAmount,
    String address,
    String remark,
    String colorTag
) {
}
