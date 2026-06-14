package com.schedule.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 班级实体 —— 对应表 {@code klass}（避免与 Java 关键字 {@code class} 冲突，统一用 klass）。
 *
 * <p>一个班级隶属于一个校区（campus_id），承载计费规则。一次具体的上课会落到 schedule。
 * 删除班级需先确保下方无未来课表（{@code ErrorCode.KLASS_IN_USE}）。
 *
 * <p>表上有 {@code uk_klass_user_name = UNIQUE(user_id, name)}，同一用户下班级名唯一。
 * 计费枚举 {@code PER_SESSION}（按次）/ {@code PER_HOUR}（按小时）由 CHECK 约束保证。
 */
@Data
@TableName("klass")
public class Klass {

    /** 主键，BIGSERIAL 自增。 */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /** 所属用户 ID，外键 {@code app_user.id}。 */
    @TableField("user_id")
    private Long userId;

    /** 所属校区 ID，外键 {@code campus.id}。 */
    @TableField("campus_id")
    private Long campusId;

    /** 班级名称（同用户下唯一），如"钢琴初级班"。 */
    private String name;

    /** 计费模式：{@code PER_SESSION} 按次 / {@code PER_HOUR} 按小时。受 DB CHECK 约束。 */
    @TableField("fee_mode")
    private String feeMode;

    /** 单次或单小时的费用金额，DECIMAL(10,2)，非负。 */
    @TableField("fee_amount")
    private BigDecimal feeAmount;

    /** 颜色标签（前端日历色块）：purple/blue/orange/green/red 等约定值。 */
    @TableField("color_tag")
    private String colorTag;

    /** 创建时间（数据库 NOW() 默认值）。 */
    @TableField("created_at")
    private LocalDateTime createdAt;
}
