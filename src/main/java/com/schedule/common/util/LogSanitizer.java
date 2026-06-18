package com.schedule.common.util;

/**
 * 日志脱敏工具：把敏感标识掩码后再写日志，避免 openid / token / 手机号等明文落盘。
 *
 * <p>使用约定：业务日志<b>默认只打 userId、资源 id、数量、错误码</b>等非敏感字段，不打这些敏感值；
 * 仅当排障确需定位到具体身份时，才用本类的掩码结果（保留首尾、中间打码），绝不输出原文。
 *
 * <p>无状态、线程安全。所有方法对 null / 过短输入做兜底，返回固定占位而非抛异常，避免日志语句反噬业务。
 */
public final class LogSanitizer {

    private LogSanitizer() {
    }

    /** null / 空值的统一占位。 */
    private static final String NULL_MASK = "null";

    /**
     * 掩码微信 openid 等长标识：保留前 4 + 后 4，中间用 {@code ****} 代替。
     *
     * @param openid 原始 openid，可为 null
     * @return 掩码串（如 {@code oABC****WXYZ}）；过短或为空时返回 {@code ***}
     */
    public static String maskOpenid(String openid) {
        return maskKeepEnds(openid, 4, 4);
    }

    /**
     * 掩码 JWT / access_token 等令牌：仅保留前 6 位，其余打码，绝不输出完整 token。
     *
     * @param token 原始令牌，可为 null
     * @return 掩码串（如 {@code eyJhbG****}）；为空时返回 {@code ***}
     */
    public static String maskToken(String token) {
        if (token == null || token.isBlank()) {
            return "***";
        }
        String t = token.trim();
        int keep = Math.min(6, t.length());
        return t.substring(0, keep) + "****";
    }

    /**
     * 掩码手机号：保留前 3 + 后 4（如 {@code 138****8000}）。
     *
     * @param mobile 原始手机号，可为 null
     * @return 掩码串；非 11 位或为空时返回 {@code ***}
     */
    public static String maskMobile(String mobile) {
        if (mobile == null || mobile.length() != 11) {
            return "***";
        }
        return mobile.substring(0, 3) + "****" + mobile.substring(7);
    }

    /** 通用：保留首 {@code head} 位与尾 {@code tail} 位，中间统一 {@code ****}。 */
    private static String maskKeepEnds(String value, int head, int tail) {
        if (value == null) {
            return NULL_MASK;
        }
        String v = value.trim();
        if (v.length() <= head + tail) {
            return "***";
        }
        return v.substring(0, head) + "****" + v.substring(v.length() - tail);
    }
}
