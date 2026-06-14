package com.schedule.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * 订阅消息相关配置。对应 yml 前缀 {@code notify.reminder}。
 *
 * <p>{@link #templateId} 是夜间扫描时唯一使用的模板；如未来支持多模板，
 * 可改成 List 或单独的子配置组，并在 {@code NotifyServiceImpl#scanAndSend} 里循环。
 */
@Data
@Component
@ConfigurationProperties(prefix = "notify.reminder")
public class NotifyProperties {

    /**
     * 微信订阅消息模板 ID。模板字段约定：
     * {@code date4} 日程时间、{@code thing1} 班级、{@code thing10} 地点、{@code thing2} 提醒内容。
     */
    private String templateId;

    /** 点击订阅消息跳转到的小程序页面路径，如 {@code pages/index/index}。 */
    private String page;

    /**
     * thing2 提醒内容的文案模板，支持占位符 {@code {time}}/{@code {campus}}/{@code {klass}}。
     * 渲染后会按微信规则截断到 20 字。
     */
    private String contentTemplate;
}
