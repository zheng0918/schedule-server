package com.schedule.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class KlassRequest {

    @NotBlank
    @Size(max = 64)
    private String name;

    @NotNull
    private Long campusId;

    @NotBlank
    @Pattern(regexp = "PER_SESSION|PER_HOUR")
    private String feeMode;

    @NotNull
    @DecimalMin("0.00")
    private BigDecimal feeAmount;

    @Size(max = 16)
    private String colorTag;
}
