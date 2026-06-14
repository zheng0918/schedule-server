package com.schedule.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalTime;

/**
 * 课表新增 / 修改请求体 —— 对应 {@code POST /api/schedule} 与 {@code PUT /api/schedule/{id}}。
 *
 * <p>注意：DB CHECK 约束 {@code end_time > start_time}；
 * Service 层会额外校验 klass 归属当前用户。
 */
@Data
public class ScheduleRequest {

    /** 上课日期，必填。 */
    @NotNull
    private LocalDate courseDate;

    /** 开始时间，必填。 */
    @NotNull
    private LocalTime startTime;

    /** 结束时间，必填，必须晚于 startTime。 */
    @NotNull
    private LocalTime endTime;

    /** 班级 ID，必填，必须属于当前登录用户。 */
    @NotNull
    private Long klassId;

    /** 备注，可选，最长 256。 */
    @Size(max = 256)
    private String note;
}
