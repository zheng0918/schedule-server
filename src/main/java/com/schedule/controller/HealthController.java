package com.schedule.controller;

import com.schedule.common.result.ApiResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * 健康检查 Controller。
 *
 * <p>{@code GET /api/health} —— 不鉴权（{@code WebMvcConfig} 已放行），
 * 供云上探活 / 反向代理上游健康判断使用。
 */
@RestController
public class HealthController {

    /**
     * 返回固定结构 {@code {"status":"ok"}}，HTTP 200。
     * 不返回任何内部信息（DB / Redis / 模型）以避免被探测。
     */
    @GetMapping("/health")
    public ApiResponse<Map<String, String>> health() {
        return ApiResponse.success(Map.of("status", "ok"));
    }
}
