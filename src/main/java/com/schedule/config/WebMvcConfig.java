package com.schedule.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Spring MVC 全局配置。
 *
 * <p>当前仅注册 {@link AuthInterceptor}：默认拦截全部路径，
 * 把不需要 token 的端点（登录、健康检查、dev 旁路）单独放行。
 */
@Configuration
public class WebMvcConfig implements WebMvcConfigurer {

    private final AuthInterceptor authInterceptor;

    public WebMvcConfig(AuthInterceptor authInterceptor) {
        this.authInterceptor = authInterceptor;
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(authInterceptor)
            .addPathPatterns("/**")
            // /auth/login：微信登录入口，不需要 token；
            // /auth/demo-login：dev-only 旁路，由 AuthDevController 自带的 @ConditionalOnProperty 决定是否生效；
            // /health：健康检查，需对外可探活。
            .excludePathPatterns("/auth/login", "/auth/demo-login", "/health");
    }
}
