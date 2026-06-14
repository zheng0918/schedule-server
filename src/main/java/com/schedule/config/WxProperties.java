package com.schedule.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * 微信小程序相关配置：appid / secret / 各接口 URL。
 *
 * <p>对应 yml 前缀 {@code wx}。{@link #miniprogramState} 决定订阅消息跳转的小程序版本，
 * 取值 developer / trial / formal，开发联调期间用 developer，发布到生产改 formal。
 */
@Data
@Component
@ConfigurationProperties(prefix = "wx")
public class WxProperties {

    /** 小程序 AppID。 */
    private String appid;

    /** 小程序 AppSecret。绝不能在响应体或日志中输出。 */
    private String secret;

    /** jscode2session 接口 URL（默认微信官方）。 */
    private String jscode2sessionUrl;

    /** access_token 获取接口 URL（默认微信官方）。 */
    private String accessTokenUrl;

    /** 订阅消息发送接口 URL（默认微信官方）。 */
    private String subscribeSendUrl;

    /** 订阅消息跳转的小程序版本：developer / trial / formal。 */
    private String miniprogramState;
}
