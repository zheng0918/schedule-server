package com.schedule.common.util;

import com.schedule.common.enums.ErrorCode;
import com.schedule.common.exception.BizException;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import lombok.Getter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.UUID;

/**
 * JWT 签发与解析工具（HMAC-SHA 签名）。
 *
 * <p>关键字段约定：
 * <ul>
 *   <li>{@code sub}（subject） —— 用户 ID（字符串形式存储）</li>
 *   <li>{@code jti} —— UUID，用于登出黑名单 key（{@code auth:jwt:blacklist:{jti}}）</li>
 *   <li>{@code exp} —— 过期时刻，由构造时的 {@code expireSeconds} 决定</li>
 * </ul>
 *
 * <p>不持有 Spring 注解：由 {@code AuthConfig} 显式 new 出 Bean，方便单元测试直接 new。
 */
public class JwtUtil {

    private static final Logger log = LoggerFactory.getLogger(JwtUtil.class);

    /** 由密钥字符串派生的 SecretKey，jjwt 据此选择 HS256/HS384/HS512。 */
    private final SecretKey key;

    /** 默认过期时长（秒），用于 LoginVO 反馈给前端。 */
    @Getter
    private final long expireSeconds;

    public JwtUtil(String secret, long expireSeconds) {
        this.key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        this.expireSeconds = expireSeconds;
    }

    /**
     * 为指定用户签发一个新的 JWT。每次签发都会生成新的 jti，确保不同会话能独立加黑名单。
     */
    public String issue(long userId) {
        Date now = new Date();
        Date expiresAt = new Date(now.getTime() + expireSeconds * 1000);
        return Jwts.builder()
            .id(UUID.randomUUID().toString())
            .subject(String.valueOf(userId))
            .issuedAt(now)
            .expiration(expiresAt)
            .signWith(key)
            .compact();
    }

    /**
     * 解析并校验签名 / 过期；任何异常统一翻译成 UNAUTHORIZED，避免泄露细节。
     */
    public Parsed parse(String token) {
        try {
            Claims claims = Jwts.parser().verifyWith(key).build().parseSignedClaims(token).getPayload();
            return new Parsed(Long.parseLong(claims.getSubject()), claims.getId(), claims.getExpiration().getTime());
        } catch (JwtException | IllegalArgumentException e) {
            // token 无效 / 过期属鉴权校验失败，按项目策略统一记 ERROR（异常 message 不含 token 明文）。
            log.error("jwt 解析失败（token 无效或已过期）", e);
            throw new BizException(ErrorCode.UNAUTHORIZED);
        }
    }

    /**
     * 解析结果。
     *
     * @param userId 用户 ID
     * @param jti JWT 唯一标识，登出黑名单使用
     * @param expiresAtMs 过期时刻（毫秒），用于计算黑名单 TTL
     */
    public record Parsed(long userId, String jti, long expiresAtMs) {
    }
}
