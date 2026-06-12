package com.schedule.controller;

import com.schedule.common.result.ApiResponse;
import com.schedule.common.util.UserContext;
import com.schedule.dto.UpdateUserRequest;
import com.schedule.service.UserService;
import com.schedule.vo.UserVO;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/user")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @GetMapping("/me")
    public ApiResponse<UserVO> me() {
        return ApiResponse.success(userService.me(UserContext.get()));
    }

    @PutMapping("/me")
    public ApiResponse<UserVO> update(@RequestBody UpdateUserRequest request) {
        return ApiResponse.success(userService.update(UserContext.get(), request));
    }
}
