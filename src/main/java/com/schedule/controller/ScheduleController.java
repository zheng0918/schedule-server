package com.schedule.controller;

import com.schedule.common.result.ApiResponse;
import com.schedule.common.util.UserContext;
import com.schedule.dto.ScheduleRequest;
import com.schedule.service.ScheduleService;
import com.schedule.vo.ScheduleVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;

/**
 * 课表接口（路径前缀 {@code /api/schedule}）。
 *
 * <p>列表按起止日期范围查询，配合前端日历控件按周/月切换；查询参数 ISO 8601 格式（yyyy-MM-dd）。
 */
@RestController
@RequestMapping("/schedule")
@RequiredArgsConstructor
public class ScheduleController {

    private final ScheduleService scheduleService;

    /**
     * 列出当前用户在 [start, end] 范围内的课表。end < start 时返回 BAD_REQUEST。
     */
    @GetMapping
    public ApiResponse<List<ScheduleVO>> list(
        @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate start,
        @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate end
    ) {
        return ApiResponse.success(scheduleService.listByUser(UserContext.get(), start, end));
    }

    /** 新增一节课（source = MANUAL）。 */
    @PostMapping
    public ApiResponse<ScheduleVO> create(@RequestBody @Valid ScheduleRequest request) {
        return ApiResponse.success(scheduleService.create(UserContext.get(), request));
    }

    /** 修改一节课。 */
    @PutMapping("/{id}")
    public ApiResponse<ScheduleVO> update(@PathVariable long id, @RequestBody @Valid ScheduleRequest request) {
        return ApiResponse.success(scheduleService.update(UserContext.get(), id, request));
    }

    /** 删除一节课。 */
    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable long id) {
        scheduleService.delete(UserContext.get(), id);
        return ApiResponse.success(null);
    }
}
