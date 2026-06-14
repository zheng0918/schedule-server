package com.schedule.dto.ai;

import java.math.BigDecimal;

/**
 * AI 解析结果中的"实体引用"：既可以指向已有 campus/klass，也可以代表一个待新建的实体。
 *
 * <p>通过 {@link #status} 区分：
 * <ul>
 *   <li>{@code EXISTING}：{@link #id} 已存在，apply 时直接复用；其它字段可能省略</li>
 *   <li>{@code NEW}：apply 时需要按 {@link #name} 等字段新建；{@link #id} 为 null</li>
 * </ul>
 *
 * @param status   EXISTING / NEW，决定 apply 行为
 * @param id       已有实体 ID（仅 EXISTING 时有意义）
 * @param name     实体名称
 * @param campusId 仅 klass 用：所属校区 ID（EXISTING 时回填）
 * @param feeMode  仅 klass 用：计费模式（NEW 时由 AI 给出）
 * @param feeAmount 仅 klass 用：计费金额
 * @param address  仅 campus 用：地址（NEW 时可由 AI 给出）
 * @param remark   仅 campus 用：备注
 * @param colorTag 仅 klass 用：颜色标签
 */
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
