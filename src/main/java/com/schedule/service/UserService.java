package com.schedule.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.schedule.dto.UpdateUserRequest;
import com.schedule.entity.User;
import com.schedule.vo.UserVO;

/**
 * 用户资料 Service：当前登录用户的资料查询与部分更新。
 */
public interface UserService extends IService<User> {

    /**
     * 查询当前用户的资料。
     *
     * @param userId 用户 ID（由 JWT 解出）
     * @return 用户资料 VO；用户不存在抛 NOT_FOUND
     */
    UserVO me(long userId);

    /**
     * 部分更新用户资料：非 null 字段覆盖，null 字段保持原值。
     *
     * @param userId 用户 ID
     * @param request 仅包含需要变更的字段
     * @return 更新后的最新用户资料
     */
    UserVO update(long userId, UpdateUserRequest request);
}
