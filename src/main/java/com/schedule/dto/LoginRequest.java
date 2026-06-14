package com.schedule.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 登录请求体 —— 对应 {@code POST /api/auth/login}。
 *
 * <p>前端调用 {@code wx.login()} 拿到的 code 必传；nickname / avatarUrl 是可选项，
 * 由前端调用 {@code wx.getUserProfile()} 拿到后顺便带上，仅用于新用户首次落库回填。
 */
@Data
public class LoginRequest {

    /** wx.login 返回的临时登录凭证 code，5 分钟内有效，只能用一次。 */
    @NotBlank(message = "code 不能为空")
    private String code;

    /**
     * 前端通过 wx.getUserProfile 拿到的昵称；新用户首次落库时使用，老用户忽略。
     */
    private String nickname;

    /**
     * 前端通过 wx.getUserProfile 拿到的头像；新用户首次落库时使用，老用户忽略。
     */
    private String avatarUrl;
}
