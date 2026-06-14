package com.schedule.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 班级新增 / 修改请求体 —— 对应 {@code POST /api/klass} 与 {@code PUT /api/klass/{id}}。
 *
 * <p>校验规则与 DB CHECK 对齐：feeMode 限定 PER_SESSION/PER_HOUR，feeAmount 非负。
 */
@Data
public class KlassRequest {

    /** 班级名，必填，最长 64，同用户下唯一。 */
    @NotBlank
    @Size(max = 64)
    private String name;

    /** 所属校区 ID，必填，必须是当前用户名下的校区。 */
    @NotNull
    private Long campusId;

    /** 计费模式：PER_SESSION 按次 / PER_HOUR 按小时。 */
    @NotBlank
    @Pattern(regexp = "PER_SESSION|PER_HOUR")
    private String feeMode;

    /** 计费金额（按次或按小时的单价），≥ 0。 */
    @NotNull
    @DecimalMin("0.00")
    private BigDecimal feeAmount;

    /** 颜色标签，可选，最长 16（前端约定 purple/blue/orange/green/red 等）。 */
    @Size(max = 16)
    private String colorTag;
}
