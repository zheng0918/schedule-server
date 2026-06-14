package com.schedule.vo;

/**
 * 登录响应体 —— {@code POST /api/auth/login} 与 {@code POST /api/auth/demo-login} 的返回。
 *
 * @param token JWT，前端放入 Authorization 头部的 Bearer
 * @param expiresIn token 有效期（秒），与 yml {@code jwt.expire-seconds} 一致
 * @param user 用户基础信息，前端登录后立即展示用
 */
public record LoginVO(String token, long expiresIn, UserInfo user) {

    /**
     * 登录时一并返回的用户摘要。
     *
     * @param id 用户 ID（后续请求由后端从 JWT 解出，前端可缓存做调试用）
     * @param nickname 昵称
     * @param avatarUrl 头像 URL
     */
    public record UserInfo(long id, String nickname, String avatarUrl) {
    }
}
