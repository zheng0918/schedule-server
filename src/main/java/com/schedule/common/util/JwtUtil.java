package com.schedule.common.util;

import com.schedule.common.enums.ErrorCode;
import com.schedule.common.exception.BizException;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import lombok.Getter;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.UUID;

public class JwtUtil {

    private final SecretKey key;
    @Getter
    private final long expireSeconds;

    public JwtUtil(String secret, long expireSeconds) {
        this.key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        this.expireSeconds = expireSeconds;
    }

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

    public Parsed parse(String token) {
        try {
            Claims claims = Jwts.parser().verifyWith(key).build().parseSignedClaims(token).getPayload();
            return new Parsed(Long.parseLong(claims.getSubject()), claims.getId(), claims.getExpiration().getTime());
        } catch (JwtException | IllegalArgumentException e) {
            throw new BizException(ErrorCode.UNAUTHORIZED);
        }
    }

    public record Parsed(long userId, String jti, long expiresAtMs) {
    }
}
