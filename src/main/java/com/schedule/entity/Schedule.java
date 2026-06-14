package com.schedule.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

/**
 * 课表实体 —— 对应表 {@code schedule}。
 *
 * <p>一行表示某个用户某天的一节具体课（绑定到某个 klass）。
 * 时间字段使用 DATE + TIME 两段，避免时区跨服务器歧义；
 * CHECK 约束 {@code end_time > start_time} 保证逻辑顺序。
 *
 * <p>{@code source} 区分手工创建（MANUAL）与 AI 解析批量落库（AI），
 * AI 撤销快照（见 {@code AiServiceImpl.undo}）会全量回滚 AI 来源的记录。
 */
@Data
@TableName("schedule")
public class Schedule {

    /** 主键，BIGSERIAL 自增。 */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /** 所属用户 ID，外键 {@code app_user.id}。 */
    @TableField("user_id")
    private Long userId;

    /** 所属班级 ID，外键 {@code klass.id}，反查校区。 */
    @TableField("klass_id")
    private Long klassId;

    /** 上课日期（仅日期，无时区）。 */
    @TableField("course_date")
    private LocalDate courseDate;

    /** 开始时间（本地时间）。 */
    @TableField("start_time")
    private LocalTime startTime;

    /** 结束时间（本地时间），必须晚于 startTime。 */
    @TableField("end_time")
    private LocalTime endTime;

    /** 备注（可选，长度 ≤ 256）。 */
    private String note;

    /** 来源：{@code MANUAL} 手工 / {@code AI} AI 解析。受 DB CHECK 约束，默认 MANUAL。 */
    private String source;

    /** 创建时间（数据库 NOW() 默认值）。 */
    @TableField("created_at")
    private LocalDateTime createdAt;
}
