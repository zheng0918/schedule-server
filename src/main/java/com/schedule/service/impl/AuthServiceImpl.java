package com.schedule.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.schedule.common.client.WxApiClient;
import com.schedule.common.enums.ErrorCode;
import com.schedule.common.exception.BizException;
import com.schedule.common.util.JwtUtil;
import com.schedule.dto.LoginRequest;
import com.schedule.entity.User;
import com.schedule.mapper.UserMapper;
import com.schedule.service.AuthService;
import com.schedule.vo.LoginVO;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.RedisConnectionFailureException;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;

/**
 * {@link AuthService} 实现：登录走微信 jscode2session，登出通过 Redis 黑名单失效 JWT。
 *
 * <p>Redis 不可用时只影响登出（黑名单写不进），不影响登录/正常请求；
 * 黑名单缺失时 JWT 在自然过期前仍有效，属于可接受的降级。
 */
@Service
@RequiredArgsConstructor
public class AuthServiceImpl extends ServiceImpl<UserMapper, User> implements AuthService {

    private final JwtUtil jwt;
    private final StringRedisTemplate redis;
    private final WxApiClient wxApi;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public LoginVO login(LoginRequest request) {
        WxApiClient.Jscode2SessionResult session = wxApi.jscode2session(request.getCode());

        User user = getOne(Wrappers.<User>lambdaQuery().eq(User::getOpenid, session.openid()), false);
        if (user == null) {
            user = new User();
            user.setOpenid(session.openid());
            user.setUnionid(session.unionid());
            String nickname = request.getNickname();
            user.setNickname(nickname == null || nickname.isBlank() ? "课表老师" : nickname);
            String avatarUrl = request.getAvatarUrl();
            user.setAvatarUrl(avatarUrl == null ? "" : avatarUrl);
            save(user);
        } else if (user.getUnionid() == null && session.unionid() != null) {
            // 老用户首次拿到 unionid 时回填，方便后续多平台打通。
            user.setUnionid(session.unionid());
            updateById(user);
        }

        String token = jwt.issue(user.getId());
        LoginVO.UserInfo userInfo = new LoginVO.UserInfo(user.getId(), user.getNickname(), user.getAvatarUrl());
        return new LoginVO(token, jwt.getExpireSeconds(), userInfo);
    }

    @Override
    public LoginVO demoLogin(long userId) {
        User user = getById(userId);
        if (user == null) {
            throw new BizException(ErrorCode.NOT_FOUND, "用户不存在");
        }
        String token = jwt.issue(user.getId());
        LoginVO.UserInfo userInfo = new LoginVO.UserInfo(user.getId(), user.getNickname(), user.getAvatarUrl());
        return new LoginVO(token, jwt.getExpireSeconds(), userInfo);
    }

    @Override
    public void logout(String token) {
        JwtUtil.Parsed parsed = jwt.parse(token);
        long remainMs = parsed.expiresAtMs() - System.currentTimeMillis();
        if (remainMs <= 0) {
            return;
        }
        try {
            redis.opsForValue().set("auth:jwt:blacklist:" + parsed.jti(), "1", Duration.ofMillis(remainMs));
        } catch (RedisConnectionFailureException ignored) {
        }
    }
}
