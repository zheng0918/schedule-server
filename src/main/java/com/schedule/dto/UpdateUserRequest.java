package com.schedule.dto;

import lombok.Data;

/**
 * 用户资料更新请求体 —— 对应 {@code PUT /api/user/me}。
 *
 * <p>非 null 字段会被覆盖；null 字段保持原值（partial update 语义）。
 */
@Data
public class UpdateUserRequest {

    /** 新昵称；null 表示不修改。 */
    private String nickname;

    /** 新头像 URL；null 表示不修改。 */
    private String avatarUrl;

    /** 手机号；null 表示不修改。当前未启用授权流程，主要供后台/调试使用。 */
    private String phone;
}
