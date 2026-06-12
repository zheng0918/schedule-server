package com.schedule.config;

import com.schedule.common.enums.ErrorCode;
import com.schedule.common.exception.BizException;
import com.schedule.common.util.JwtUtil;
import com.schedule.common.util.UserContext;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.RedisConnectionFailureException;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
@RequiredArgsConstructor
public class AuthInterceptor implements HandlerInterceptor {

    private final JwtUtil jwt;
    private final StringRedisTemplate redis;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        String auth = request.getHeader("Authorization");
        if (auth == null || !auth.startsWith("Bearer ")) {
            throw new BizException(ErrorCode.UNAUTHORIZED);
        }
        JwtUtil.Parsed parsed = jwt.parse(auth.substring(7));
        try {
            if (redis.hasKey("auth:jwt:blacklist:" + parsed.jti())) {
                throw new BizException(ErrorCode.UNAUTHORIZED);
            }
        } catch (RedisConnectionFailureException ignored) {
        }
        UserContext.set(parsed.userId());
        return true;
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) {
        UserContext.clear();
    }
}
