package com.schedule.controller;

import com.schedule.common.result.ApiResponse;
import com.schedule.common.util.UserContext;
import com.schedule.service.StatsService;
import com.schedule.vo.StatsDetailVO;
import com.schedule.vo.StatsFeeDetailVO;
import com.schedule.vo.StatsHistoryVO;
import com.schedule.vo.StatsSummaryVO;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.YearMonth;

@RestController
@RequestMapping("/stats")
@RequiredArgsConstructor
public class StatsController {

    private final StatsService statsService;

    @GetMapping("/summary")
    public ApiResponse<StatsSummaryVO> summary(@RequestParam String month) {
        return ApiResponse.success(statsService.summary(UserContext.get(), YearMonth.parse(month)));
    }

    @GetMapping("/detail")
    public ApiResponse<StatsDetailVO> detail(@RequestParam String month) {
        return ApiResponse.success(statsService.detail(UserContext.get(), YearMonth.parse(month)));
    }

    @GetMapping("/fee-detail")
    public ApiResponse<StatsFeeDetailVO> feeDetail(@RequestParam String month) {
        return ApiResponse.success(statsService.feeDetail(UserContext.get(), YearMonth.parse(month)));
    }

    @GetMapping("/history")
    public ApiResponse<StatsHistoryVO> history(@RequestParam String month) {
        return ApiResponse.success(statsService.history(UserContext.get(), YearMonth.parse(month)));
    }
}
