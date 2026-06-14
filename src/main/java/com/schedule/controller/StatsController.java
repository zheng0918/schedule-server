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

/**
 * 统计接口（路径前缀 {@code /api/stats}）。所有接口按月查询，month 参数格式 {@code yyyy-MM}。
 *
 * <p>当前没有做缓存：每次请求实时聚合数据库。如未来量大需要缓存，
 * 应在 Service 层用 Redis 缓存月份维度结果，注意写课表 / 班级 / 校区时失效。
 */
@RestController
@RequestMapping("/stats")
@RequiredArgsConstructor
public class StatsController {

    private final StatsService statsService;

    /** 顶部摘要：本周/本月课时、上月对比、班级/校区数、本月预估费用。 */
    @GetMapping("/summary")
    public ApiResponse<StatsSummaryVO> summary(@RequestParam String month) {
        return ApiResponse.success(statsService.summary(UserContext.get(), YearMonth.parse(month)));
    }

    /** 班级维度的统计明细：课时 / 应收 / 占比。 */
    @GetMapping("/detail")
    public ApiResponse<StatsDetailVO> detail(@RequestParam String month) {
        return ApiResponse.success(statsService.detail(UserContext.get(), YearMonth.parse(month)));
    }

    /** 单次课的收费明细（账单页用）。 */
    @GetMapping("/fee-detail")
    public ApiResponse<StatsFeeDetailVO> feeDetail(@RequestParam String month) {
        return ApiResponse.success(statsService.feeDetail(UserContext.get(), YearMonth.parse(month)));
    }

    /** 历史课表（带状态文案 COMPLETED / SCHEDULED）。 */
    @GetMapping("/history")
    public ApiResponse<StatsHistoryVO> history(@RequestParam String month) {
        return ApiResponse.success(statsService.history(UserContext.get(), YearMonth.parse(month)));
    }
}
