package com.schedule.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.schedule.dto.UpdateUserRequest;
import com.schedule.entity.User;
import com.schedule.vo.UserVO;

public interface UserService extends IService<User> {

    UserVO me(long userId);

    UserVO update(long userId, UpdateUserRequest request);
}
