package com.schedule.common.util;

import com.schedule.common.enums.ErrorCode;
import com.schedule.common.exception.BizException;

/**
 * 请求级别的"当前用户"上下文。
 *
 * <p>{@link com.schedule.config.AuthInterceptor#preHandle} 把 JWT 解出的 userId
 * 放进 ThreadLocal；Controller 直接调用 {@link #get()} 拿到。
 *
 * <p>{@link com.schedule.config.AuthInterceptor#afterCompletion} 必须调用 {@link #clear()}
 * 清理，避免线程池复用时 userId 串到下个请求。
 */
public final class UserContext {

    /** ThreadLocal 持有当前线程的 userId。 */
    private static final ThreadLocal<Long> CURRENT = new ThreadLocal<>();

    private UserContext() {
    }

    /** 由拦截器写入。 */
    public static void set(Long userId) {
        CURRENT.set(userId);
    }

    /**
     * 取当前用户 ID；缺失（未登录或拦截器未生效）抛 UNAUTHORIZED。
     * Controller 直接调用，不必判空。
     */
    public static Long get() {
        Long userId = CURRENT.get();
        if (userId == null) {
            throw new BizException(ErrorCode.UNAUTHORIZED);
        }
        return userId;
    }

    /** 必须在请求结束时调用，否则线程池复用会泄露 userId。 */
    public static void clear() {
        CURRENT.remove();
    }
}
