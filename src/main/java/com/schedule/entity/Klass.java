package com.schedule.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("klass")
public class Klass {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @TableField("user_id")
    private Long userId;

    @TableField("campus_id")
    private Long campusId;

    private String name;

    @TableField("fee_mode")
    private String feeMode;

    @TableField("fee_amount")
    private BigDecimal feeAmount;

    @TableField("color_tag")
    private String colorTag;

    @TableField("created_at")
    private LocalDateTime createdAt;
}
