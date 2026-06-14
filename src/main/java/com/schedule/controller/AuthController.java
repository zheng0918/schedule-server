package com.schedule.controller;

import com.schedule.common.result.ApiResponse;
import com.schedule.dto.LoginRequest;
import com.schedule.service.AuthService;
import com.schedule.vo.LoginVO;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 认证相关接口：登录 + 登出。
 *
 * <p>路径前缀：{@code /api/auth}。{@code /auth/login} 在 {@link com.schedule.config.WebMvcConfig}
 * 中已放行；{@code /auth/logout} 需要带 token（由 AuthInterceptor 校验后才进得来）。
 */
@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    /**
     * 微信小程序登录。
     *
     * @param request 含 wx.login 的 code（必填）+ 可选 nickname/avatarUrl
     * @return JWT + 用户基础信息
     */
    @PostMapping("/login")
    public ApiResponse<LoginVO> login(@RequestBody @Valid LoginRequest request) {
        return ApiResponse.success(authService.login(request));
    }

    /**
     * 登出：把当前请求 Authorization 中的 JWT 加入 Redis 黑名单。
     * 客户端没带 token 也返回 success，避免无效请求暴露错误细节。
     */
    @PostMapping("/logout")
    public ApiResponse<Void> logout(HttpServletRequest request) {
        String auth = request.getHeader("Authorization");
        if (auth != null && auth.startsWith("Bearer ")) {
            authService.logout(auth.substring(7));
        }
        return ApiResponse.success(null);
    }
}
