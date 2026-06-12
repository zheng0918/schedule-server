package com.schedule.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.schedule.entity.User;
import com.schedule.vo.LoginVO;

public interface AuthService extends IService<User> {

    LoginVO login(String code);

    void logout(String token);
}
