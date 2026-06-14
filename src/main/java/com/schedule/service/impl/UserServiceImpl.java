package com.schedule.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.schedule.common.enums.ErrorCode;
import com.schedule.common.exception.BizException;
import com.schedule.dto.UpdateUserRequest;
import com.schedule.entity.User;
import com.schedule.mapper.UserMapper;
import com.schedule.service.UserService;
import com.schedule.vo.UserVO;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

/**
 * {@link UserService} 实现：用户资料的查询与部分更新。
 *
 * <p>Entity → VO 在本层完成，避免把 openid / unionid 等敏感身份字段透传给前端。
 */
@Service
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements UserService {

    @Override
    public UserVO me(long userId) {
        User user = getById(userId);
        if (user == null) {
            throw new BizException(ErrorCode.NOT_FOUND);
        }
        return new UserVO(user.getId(), user.getNickname(), user.getAvatarUrl(), user.getPhone());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public UserVO update(long userId, UpdateUserRequest request) {
        User exists = getById(userId);
        if (exists == null) {
            throw new BizException(ErrorCode.NOT_FOUND);
        }
        // 部分更新：仅 request 非 null 字段覆盖；dirty 标记控制是否真的发起 UPDATE，避免无变更也走 SQL。
        boolean dirty = false;
        if (request.getNickname() != null) { exists.setNickname(request.getNickname()); dirty = true; }
        if (request.getAvatarUrl() != null) { exists.setAvatarUrl(request.getAvatarUrl()); dirty = true; }
        if (request.getPhone() != null) { exists.setPhone(request.getPhone()); dirty = true; }
        if (dirty) {
            exists.setUpdatedAt(LocalDateTime.now());
            updateById(exists);
        }
        return me(userId);
    }
}
