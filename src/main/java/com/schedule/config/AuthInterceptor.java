package com.schedule.config;

import com.schedule.common.enums.ErrorCode;
import com.schedule.common.exception.BizException;
import com.schedule.common.util.JwtUtil;
import com.schedule.common.util.UserContext;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.redis.RedisConnectionFailureException;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * 鉴权拦截器：解析 Authorization 头里的 Bearer JWT，校验黑名单（Redis）后把 userId 放进 {@link UserContext}。
 *
 * <p>放行路径见 {@link WebMvcConfig}。鉴权失败统一抛 {@link BizException}（{@code UNAUTHORIZED}），
 * 由 {@code GlobalExceptionHandler} 翻译为 ApiResponse。
 *
 * <p>Redis 不可用时不阻塞业务请求（黑名单短时间未生效是可接受的降级）。
 */
@Component
@RequiredArgsConstructor
public class AuthInterceptor implements HandlerInterceptor {

    private static final Logger log = LoggerFactory.getLogger(AuthInterceptor.class);

    private final JwtUtil jwt;
    private final StringRedisTemplate redis;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        String auth = request.getHeader("Authorization");
        if (auth == null || !auth.startsWith("Bearer ")) {
            // 只记录 path，不记录 token 明文。
            log.error("鉴权失败：缺少 Bearer token path={}", request.getRequestURI());
            throw new BizException(ErrorCode.UNAUTHORIZED);
        }
        JwtUtil.Parsed parsed = jwt.parse(auth.substring(7));
        try {
            // 用 Boolean.TRUE.equals(...) 兜底：Spring Data Redis 在 pipeline / transaction 模式下
            // hasKey() 可返回 null，直接拆箱会 NPE。
            if (Boolean.TRUE.equals(redis.hasKey("auth:jwt:blacklist:" + parsed.jti()))) {
                log.error("鉴权失败：token 已登出（命中黑名单）userId={} path={}",
                    parsed.userId(), request.getRequestURI());
                throw new BizException(ErrorCode.UNAUTHORIZED);
            }
        } catch (RedisConnectionFailureException e) {
            // Redis 不可用：跳过黑名单检查，让正常请求继续；登出后的 token 在自然过期前仍可用，可接受。
            log.error("鉴权黑名单检查跳过：Redis 不可用 userId={} path={}",
                parsed.userId(), request.getRequestURI(), e);
        }
        UserContext.set(parsed.userId());
        return true;
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) {
        // 清理 ThreadLocal，避免线程池复用时把 userId 串到其它请求。
        UserContext.clear();
    }
}
