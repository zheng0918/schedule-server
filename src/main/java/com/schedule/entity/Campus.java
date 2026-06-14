package com.schedule.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 校区实体 —— 对应表 {@code campus}。
 *
 * <p>校区是用户维度的"上课地点"概念：每位老师可有多个校区，
 * 班级（klass）必须挂在校区下；删除校区需先确保下方无班级（{@code ErrorCode.CAMPUS_IN_USE}）。
 *
 * <p>表上有 {@code uk_campus_user_name = UNIQUE(user_id, name)}，同一用户下校区名唯一。
 */
@Data
@TableName("campus")
public class Campus {

    /** 主键，BIGSERIAL 自增。 */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /** 所属用户 ID，外键 {@code app_user.id}，必填。所有列表/CRUD 必须按 user_id 过滤。 */
    @TableField("user_id")
    private Long userId;

    /** 校区名称（同用户下唯一），如"春熙校区"。 */
    private String name;

    /** 校区地址（可选）。 */
    private String address;

    /** 校区备注（可选），例如"主校区" / "周末才开"。 */
    private String remark;

    /** 创建时间（数据库 NOW() 默认值）。 */
    @TableField("created_at")
    private LocalDateTime createdAt;
}
