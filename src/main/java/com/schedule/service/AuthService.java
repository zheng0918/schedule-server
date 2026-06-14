package com.schedule.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.schedule.dto.LoginRequest;
import com.schedule.entity.User;
import com.schedule.vo.LoginVO;

/**
 * 身份认证 Service：登录 / 登出 / 调试旁路登录。
 *
 * <p>JWT 颁发与黑名单（用于"登出后即失效"）由本服务统一管理。
 */
public interface AuthService extends IService<User> {

    /**
     * 微信小程序 jscode2session 登录：用 code 换取 openid，存在则复用、不存在则创建。
     * 新用户首次落库时会用前端传入的 nickname / avatarUrl 回填；老用户忽略这两个字段。
     *
     * @param request 登录请求（code 必填，nickname/avatarUrl 可选）
     * @return JWT + 用户信息
     */
    LoginVO login(LoginRequest request);

    /**
     * 登出：把 JWT 的 jti 加入 Redis 黑名单，剩余有效期作为 TTL，到期自动清理。
     *
     * @param token 客户端持有的 JWT 原串（不含 Bearer 前缀）
     */
    void logout(String token);

    /**
     * 调试旁路：按用户 ID 直接颁发 JWT，不走微信登录。
     * 仅在 yml `auth.demo-login.enabled=true` 时由 {@code AuthDevController} 暴露。
     *
     * @param userId 目标用户 ID（必须已存在）
     * @return JWT 与用户信息
     */
    LoginVO demoLogin(long userId);
}
