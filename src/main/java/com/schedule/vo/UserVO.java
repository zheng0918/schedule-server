package com.schedule.vo;

/**
 * 用户资料 VO —— {@code GET /api/user/me} 与 {@code PUT /api/user/me} 的返回。
 *
 * <p>不包含 openid / unionid 等敏感身份字段，避免暴露给前端。
 *
 * @param id 用户 ID
 * @param nickname 昵称
 * @param avatarUrl 头像 URL
 * @param phone 手机号
 */
public record UserVO(long id, String nickname, String avatarUrl, String phone) {
}
