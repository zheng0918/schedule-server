package com.schedule.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * DeepSeek API 配置。对应 yml 前缀 {@code ai.deepseek}。
 *
 * <p>DeepSeek 提供与 OpenAI 兼容的 chat completions 接口；
 * 本项目固定用 JSON 模式输出（{@code response_format=json_object}），由 {@link com.schedule.common.client.DeepSeekApiClient} 封装。
 */
@Data
@Component
@ConfigurationProperties(prefix = "ai.deepseek")
public class DeepSeekProperties {

    /** API 基础 URL（不含路径，如 {@code https://api.deepseek.com}）。 */
    private String baseUrl;

    /** API Key（{@code sk-...}）。绝不能在响应体或日志中输出。 */
    private String apiKey;

    /** 模型名，如 {@code deepseek-chat}。 */
    private String model;

    /** 采样温度 0~1，越低越确定性，课表解析建议 0.2。 */
    private Double temperature;

    /** 单次请求超时（毫秒），同时影响连接超时（取 min(timeout, 10s)）。 */
    private Integer timeoutMs;

    /** 最大重试次数（不含首次），失败累计达到 maxRetries+1 才抛错。 */
    private Integer maxRetries;
}
