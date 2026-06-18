package com.schedule.common.client;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.schedule.common.enums.ErrorCode;
import com.schedule.common.exception.BizException;
import com.schedule.config.WxProperties;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.redis.RedisConnectionFailureException;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.util.UriComponentsBuilder;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Duration;
import java.util.HexFormat;
import java.util.Map;
import java.util.concurrent.atomic.AtomicReference;

/**
 * 微信小程序 API 客户端，封装三件事：
 * <ol>
 *   <li>{@link #jscode2session(String)} —— 用 wx.login 的 code 换取 openid / unionid / session_key。</li>
 *   <li>{@link #getAccessToken()} —— 获取并缓存全局 access_token；优先 Redis，Redis 不可用时回落进程内缓存。</li>
 *   <li>{@link #sendSubscribeMessage(String, String, String, Map)} —— 调订阅消息发送接口，access_token 失效自动刷新重试一次。</li>
 * </ol>
 *
 * <p>所有微信错误码统一通过 {@link BizException} 上抛；调用方可按 errcode 判断后续动作（如清 quota）。
 */
@Component
@RequiredArgsConstructor
public class WxApiClient {

    private static final Logger log = LoggerFactory.getLogger(WxApiClient.class);

    private final WxProperties wx;
    private final RestClient.Builder restClientBuilder;
    private final StringRedisTemplate redis;
    private final ObjectMapper objectMapper;

    /**
     * Redis 不可用时的进程内访问令牌兜底缓存。
     * 仅在 Redis 中断且 token 仍在有效期内时使用；进程重启后清空。
     */
    private final AtomicReference<CachedToken> localTokenFallback = new AtomicReference<>();

    private RestClient restClient() {
        return restClientBuilder.build();
    }

    /**
     * 调微信 jscode2session：把临时 code 换为 openid。
     *
     * @param code wx.login 返回的临时凭证（一次性、5 分钟有效）
     * @return 解析后的 openid / unionid / session_key
     * @throws BizException BAD_REQUEST —— 网络错误、errcode 非 0、openid 缺失等
     */
    public Jscode2SessionResult jscode2session(String code) {
        String jsCode = code == null ? "" : code.trim();
        if (isObviouslyInvalidCode(jsCode)) {
            log.error("jscode2session rejected invalid local code codeLength={} codeHash={}",
                jsCode.length(), codeHash(jsCode));
            throw new BizException(ErrorCode.BAD_REQUEST, "微信登录失败：code 无效");
        }

        String url = UriComponentsBuilder.fromUriString(wx.getJscode2sessionUrl())
            .queryParam("appid", wx.getAppid())
            .queryParam("secret", wx.getSecret())
            .queryParam("js_code", jsCode)
            .queryParam("grant_type", "authorization_code")
            .encode()
            .build()
            .toUriString();

        String body;
        try {
            body = restClient().get().uri(url).retrieve().body(String.class);
        } catch (Exception e) {
            log.error("jscode2session http error", e);
            throw new BizException(ErrorCode.BAD_REQUEST, "微信登录失败：网络错误");
        }
        JsonNode node = readTree(body);
        int errcode = node.path("errcode").asInt(0);
        if (errcode != 0) {
            // 常见 errcode：40029 invalid code / 45011 frequency limit / 40226 high risk user。
            String errmsg = node.path("errmsg").asText("");
            log.error("jscode2session errcode={} errmsg={} codeLength={} codeHash={}",
                errcode, errmsg, jsCode.length(), codeHash(jsCode));
            throw new BizException(ErrorCode.BAD_REQUEST, "微信登录失败：" + errcode);
        }
        String openid = node.path("openid").asText(null);
        if (openid == null || openid.isEmpty()) {
            throw new BizException(ErrorCode.BAD_REQUEST, "微信登录失败：openid 缺失");
        }
        String unionid = node.path("unionid").asText(null);
        String sessionKey = node.path("session_key").asText(null);
        return new Jscode2SessionResult(openid, unionid, sessionKey);
    }

    /**
     * 获取微信全局 access_token。先查 Redis；Redis 不可用回落进程内缓存；都没命中就实时调微信。
     *
     * <p>缓存 TTL = 微信返回的 expires_in - 200s，避免在过期边界用到无效 token。
     */
    public String getAccessToken() {
        String cacheKey = "wx:access_token:" + wx.getAppid();
        try {
            String cached = redis.opsForValue().get(cacheKey);
            if (cached != null && !cached.isEmpty()) {
                return cached;
            }
        } catch (RedisConnectionFailureException e) {
            // Redis 拿不到时尝试进程内缓存，避免单点拖垮整个订阅消息任务。
            log.error("get access_token：Redis 不可用，回落进程内缓存", e);
            CachedToken local = localTokenFallback.get();
            if (local != null && local.expiresAtMs > System.currentTimeMillis()) {
                return local.token;
            }
        }

        String url = UriComponentsBuilder.fromUriString(wx.getAccessTokenUrl())
            .queryParam("grant_type", "client_credential")
            .queryParam("appid", wx.getAppid())
            .queryParam("secret", wx.getSecret())
            .build(false)
            .toUriString();

        String body;
        try {
            body = restClient().get().uri(url).retrieve().body(String.class);
        } catch (Exception e) {
            log.error("get access_token http error", e);
            throw new BizException(ErrorCode.INTERNAL, "微信 access_token 获取失败");
        }
        JsonNode node = readTree(body);
        int errcode = node.path("errcode").asInt(0);
        if (errcode != 0) {
            log.error("get access_token errcode={} errmsg={}", errcode, node.path("errmsg").asText(""));
            throw new BizException(ErrorCode.INTERNAL, "微信 access_token 获取失败：" + errcode);
        }
        String token = node.path("access_token").asText(null);
        int expiresIn = node.path("expires_in").asInt(7200);
        if (token == null || token.isEmpty()) {
            throw new BizException(ErrorCode.INTERNAL, "微信 access_token 解析失败");
        }
        // 比微信声明的 expires_in 早 200s 失效，避免边界请求带过期 token。
        long ttl = Math.max(60, expiresIn - 200);
        try {
            redis.opsForValue().set(cacheKey, token, Duration.ofSeconds(ttl));
        } catch (RedisConnectionFailureException e) {
            // Redis 写失败不算致命错误；回落进程内缓存即可。
            log.error("get access_token：Redis 写入失败，仅回落进程内缓存", e);
        }
        localTokenFallback.set(new CachedToken(token, System.currentTimeMillis() + ttl * 1000L));
        return token;
    }

    /**
     * 发送一次订阅消息。
     *
     * @param openid 目标用户 openid
     * @param templateId 模板 ID
     * @param page 跳转的小程序页面路径
     * @param data 模板字段值，结构 {@code {"thing1": {"value": "..."}, ...}}
     * @return 发送结果（success + errcode + errmsg）
     */
    public SendResult sendSubscribeMessage(String openid,
                                           String templateId,
                                           String page,
                                           Map<String, Object> data) {
        return doSendSubscribeMessage(openid, templateId, page, data, true);
    }

    /**
     * 真正的发送逻辑。allowRetry 控制 access_token 失效后是否自动刷新并重试，防止无限循环。
     */
    private SendResult doSendSubscribeMessage(String openid,
                                              String templateId,
                                              String page,
                                              Map<String, Object> data,
                                              boolean allowRetry) {
        String token = getAccessToken();
        String url = wx.getSubscribeSendUrl() + "?access_token=" + token;
        Map<String, Object> payload = Map.of(
            "touser", openid,
            "template_id", templateId,
            "page", page == null ? "" : page,
            "miniprogram_state", wx.getMiniprogramState() == null ? "developer" : wx.getMiniprogramState(),
            "lang", "zh_CN",
            "data", data
        );
        String body;
        try {
            body = restClient().post().uri(url)
                .body(payload)
                .retrieve()
                .body(String.class);
        } catch (Exception e) {
            log.error("subscribeMessage.send http error", e);
            return new SendResult(false, -1, e.getMessage());
        }
        JsonNode node = readTree(body);
        int errcode = node.path("errcode").asInt(0);
        String errmsg = node.path("errmsg").asText("");
        if (errcode == 0) {
            return new SendResult(true, 0, "ok");
        }
        // 40001 / 42001：access_token 失效，强制刷新后重试一次。
        if ((errcode == 40001 || errcode == 42001) && allowRetry) {
            try {
                redis.delete("wx:access_token:" + wx.getAppid());
            } catch (RedisConnectionFailureException e) {
                log.error("subscribeMessage.send：刷新 access_token 时 Redis 删除失败，仅清进程内缓存", e);
            }
            localTokenFallback.set(null);
            return doSendSubscribeMessage(openid, templateId, page, data, false);
        }
        return new SendResult(false, errcode, errmsg);
    }

    /** 解析 JSON，失败统一翻译为 INTERNAL，避免把异常细节直接透传。 */
    private JsonNode readTree(String body) {
        try {
            return objectMapper.readTree(body == null ? "{}" : body);
        } catch (Exception e) {
            log.error("微信响应解析失败", e);
            throw new BizException(ErrorCode.INTERNAL, "微信响应解析失败");
        }
    }

    private boolean isObviouslyInvalidCode(String code) {
        return code.isEmpty()
            || "undefined".equalsIgnoreCase(code)
            || "null".equalsIgnoreCase(code)
            || "[object Object]".equals(code);
    }

    private String codeHash(String code) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256").digest(code.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digest, 0, 6);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 unavailable", e);
        }
    }

    /**
     * jscode2session 解析结果。
     *
     * @param openid 微信小程序用户唯一标识（本 appid 维度，必有）
     * @param unionid 开放平台联合 ID（未配置开放平台时为 null）
     * @param sessionKey 微信会话密钥（解密 encryptedData 用，当前未启用）
     */
    public record Jscode2SessionResult(String openid, String unionid, String sessionKey) {
    }

    /**
     * 订阅消息发送结果。
     *
     * @param success 微信 errcode == 0
     * @param errcode 微信错误码（HTTP 异常时为 -1）
     * @param errmsg 微信错误文案 / 异常信息
     */
    public record SendResult(boolean success, int errcode, String errmsg) {
    }

    /** 进程内缓存的 access_token + 过期时刻。 */
    private record CachedToken(String token, long expiresAtMs) {
    }
}
