package com.schedule.vo;

import java.math.BigDecimal;

/**
 * 班级响应 VO —— 用于班级列表 / 详情。携带 campusName 避免前端二次请求。
 *
 * @param id 班级 ID
 * @param name 班级名
 * @param campusId 所属校区 ID
 * @param campusName 所属校区名（join 自 campus 表）
 * @param feeMode 计费模式 PER_SESSION/PER_HOUR
 * @param feeAmount 计费金额
 * @param colorTag 颜色标签
 */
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
