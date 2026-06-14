package com.schedule.controller;

import com.schedule.common.result.ApiResponse;
import com.schedule.service.AuthService;
import com.schedule.vo.LoginVO;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 调试用旁路接口：仅在 yml `auth.demo-login.enabled=true` 时生效。
 *
 * <p>用途：本地调试时以 V2 种子用户（1001 李老师 / 1002 王老师）身份登录，
 * 体验现成的校区 / 班级 / 课表 / 统计 / AI 数据，避免每次都跑微信 jscode2session。
 *
 * <p>生产环境必须保持开关 false，否则任何人凭 userId 即可登录任意账号。
 *
 * <p>对应放行路径：{@code WebMvcConfig#addInterceptors} 已将 {@code /auth/demo-login}
 * 加入 AuthInterceptor 的 excludePathPatterns。
 */
@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
@ConditionalOnProperty(prefix = "auth.demo-login", name = "enabled", havingValue = "true")
public class AuthDevController {

    private final AuthService authService;

    /**
     * 直接为指定用户颁发 JWT。
     *
     * @param userId 目标用户 ID（必须已存在；不存在返回 NOT_FOUND）
     * @return 与正常登录相同结构的 LoginVO（含 token / 过期时长 / 用户信息）
     */
    @PostMapping("/demo-login")
    public ApiResponse<LoginVO> demoLogin(@RequestParam @NotNull Long userId) {
        return ApiResponse.success(authService.demoLogin(userId));
    }
}
