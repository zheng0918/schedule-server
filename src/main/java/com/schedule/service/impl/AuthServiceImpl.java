package com.schedule.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.schedule.common.util.JwtUtil;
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

@Service
@RequiredArgsConstructor
public class AuthServiceImpl extends ServiceImpl<UserMapper, User> implements AuthService {

    private final JwtUtil jwt;
    private final StringRedisTemplate redis;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public LoginVO login(String code) {
        // TODO: 接入微信 jscode2session，替换下面 demo 计算的 openid。
        //       真实流程：POST wx.jscode2session-url?appid=...&secret=...&js_code={code}&grant_type=authorization_code
        //       从响应中取真实 openid / unionid / session_key。
        String openid = "demo_" + Math.abs(code.hashCode());

        User user = getOne(Wrappers.<User>lambdaQuery().eq(User::getOpenid, openid), false);
        if (user == null) {
            user = new User();
            user.setOpenid(openid);
            // TODO: 真实业务应使用微信用户授权返回的昵称 / 头像（wx.getUserProfile / 解密 encryptedData）。
            //       下面的 "课表老师" + 空头像 仅作为新用户首次落库时的占位，需在用户授权后回填。
            user.setNickname("课表老师");
            user.setAvatarUrl("");
            save(user);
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
