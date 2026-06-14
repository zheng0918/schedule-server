package com.schedule.common.client;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.schedule.common.enums.ErrorCode;
import com.schedule.common.exception.BizException;
import com.schedule.config.DeepSeekProperties;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import jakarta.annotation.PostConstruct;
import org.springframework.http.MediaType;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * DeepSeek chat completions 客户端（OpenAI 兼容协议）。
 *
 * <p>固定使用 JSON 模式输出（{@code response_format=json_object}），由业务层自行校验 JSON 结构。
 * 支持简单的同步重试：失败 {@link DeepSeekProperties#getMaxRetries() max-retries} 次后才上抛。
 */
@Component
@RequiredArgsConstructor
public class DeepSeekApiClient {

    private static final Logger log = LoggerFactory.getLogger(DeepSeekApiClient.class);

    private final DeepSeekProperties cfg;
    private final ObjectMapper objectMapper;

    /** 实际的 HTTP 客户端，在 {@link #init()} 中按超时配置构建。 */
    private RestClient restClient;

    /**
     * 构造完成后构建 RestClient：注入 baseUrl、Authorization 头、连接/读取超时。
     * 连接超时取 min(timeout, 10s)，读取超时直接用 timeout。
     */
    @PostConstruct
    void init() {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        int timeout = cfg.getTimeoutMs() == null ? 30_000 : cfg.getTimeoutMs();
        factory.setConnectTimeout(Math.min(timeout, 10_000));
        factory.setReadTimeout(timeout);
        this.restClient = RestClient.builder()
            .baseUrl(cfg.getBaseUrl())
            .requestFactory(factory)
            .defaultHeader("Authorization", "Bearer " + cfg.getApiKey())
            .defaultHeader("Content-Type", MediaType.APPLICATION_JSON_VALUE)
            .build();
    }

    /**
     * 调用 chat/completions，强制 JSON 输出，最多重试 {@code maxRetries} 次。
     *
     * @param systemPrompt 系统提示（约束模型行为与返回结构）
     * @param userPrompt 用户消息（包含上下文与待解析文本）
     * @return 模型返回 JSON 解析后的根节点；空响应 / JSON 解析失败一律算作 attempt 失败
     * @throws BizException INTERNAL —— 所有重试耗尽
     */
    public JsonNode chatJson(String systemPrompt, String userPrompt) {
        // 构造 OpenAI 兼容协议的 payload：messages 数组 + JSON 输出模式。
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("model", cfg.getModel());
        payload.put("temperature", cfg.getTemperature() == null ? 0.2 : cfg.getTemperature());
        payload.put("response_format", Map.of("type", "json_object"));
        List<Map<String, String>> messages = new ArrayList<>();
        messages.add(Map.of("role", "system", "content", systemPrompt));
        messages.add(Map.of("role", "user", "content", userPrompt));
        payload.put("messages", messages);

        int maxAttempts = (cfg.getMaxRetries() == null ? 0 : cfg.getMaxRetries()) + 1;
        Exception last = null;
        for (int i = 0; i < maxAttempts; i++) {
            try {
                String body = restClient.post()
                    .uri("/chat/completions")
                    .body(payload)
                    .retrieve()
                    .body(String.class);
                JsonNode root = objectMapper.readTree(body == null ? "{}" : body);
                // OpenAI 兼容协议：choices[0].message.content 即为模型生成内容（已是 JSON 字符串）。
                String content = root.path("choices").path(0).path("message").path("content").asText("");
                if (content.isEmpty()) {
                    throw new IllegalStateException("empty completion content");
                }
                return objectMapper.readTree(content);
            } catch (Exception e) {
                last = e;
                log.warn("deepseek call failed (attempt {}/{}): {}", i + 1, maxAttempts, e.toString());
            }
        }
        log.error("deepseek call exhausted retries", last);
        throw new BizException(ErrorCode.INTERNAL, "AI 解析失败");
    }
}
