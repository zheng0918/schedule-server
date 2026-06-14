package com.schedule.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * 认证模块的开关型配置。对应 yml 前缀 {@code auth}。
 *
 * <p>实际使用通过 {@code @ConditionalOnProperty} 直接读 yml key（如 {@code AuthDevController}）；
 * 本类的存在主要是让 IDE 能识别配置项，避免"unknown property"警告，
 * 也便于后续扩展（增加其它开关时统一聚拢在这里）。
 */
@Data
@Component
@ConfigurationProperties(prefix = "auth")
public class AuthProperties {

    /** dev 调试旁路开关。 */
    private DemoLogin demoLogin = new DemoLogin();

    @Data
    public static class DemoLogin {
        /**
         * 是否启用 {@code /api/auth/demo-login}：开启后可按 userId 直接颁发 JWT，跳过微信登录。
         * 生产环境必须保持 false。
         */
        private boolean enabled = false;
    }
}
