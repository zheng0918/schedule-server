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

@RestController
@RequestMapping("/schedule")
@RequiredArgsConstructor
public class ScheduleController {

    private final ScheduleService scheduleService;

    @GetMapping
    public ApiResponse<List<ScheduleVO>> list(
        @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate start,
        @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate end
    ) {
        return ApiResponse.success(scheduleService.listByUser(UserContext.get(), start, end));
    }

    @PostMapping
    public ApiResponse<ScheduleVO> create(@RequestBody @Valid ScheduleRequest request) {
        return ApiResponse.success(scheduleService.create(UserContext.get(), request));
    }

    @PutMapping("/{id}")
    public ApiResponse<ScheduleVO> update(@PathVariable long id, @RequestBody @Valid ScheduleRequest request) {
        return ApiResponse.success(scheduleService.update(UserContext.get(), id, request));
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable long id) {
        scheduleService.delete(UserContext.get(), id);
        return ApiResponse.success(null);
    }
}
