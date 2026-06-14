package com.schedule.config;

import com.schedule.common.util.JwtUtil;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

/**
 * 认证相关的基础 Bean：
 * <ul>
 *   <li>{@link JwtUtil} 单例：从 yml 注入 secret / 过期时长。</li>
 *   <li>共享的 {@link RestClient.Builder}：业务层（{@code WxApiClient} 等）按需 {@code .build()} 出实例。
 *       DeepSeek 客户端不复用这个 Builder，它需要单独的超时配置。</li>
 * </ul>
 */
@Configuration
public class AuthConfig {

    /** JWT 工具：HMAC-SHA 签名，密钥来自 yml {@code jwt.secret}。 */
    @Bean
    public JwtUtil jwtUtil(@Value("${jwt.secret}") String secret,
                           @Value("${jwt.expire-seconds}") long expireSeconds) {
        return new JwtUtil(secret, expireSeconds);
    }

    /** 默认 RestClient.Builder。需要自定义超时 / 默认头时，业务层再单独配。 */
    @Bean
    public RestClient.Builder restClientBuilder() {
        return RestClient.builder();
    }
}
