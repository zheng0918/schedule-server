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

/**
 * 当前登录用户的资料接口（路径前缀 {@code /api/user}）。
 *
 * <p>"当前用户"由 {@code AuthInterceptor} 把 JWT 解出的 userId 放进 {@link UserContext}，
 * Controller 不接收 userId 入参，避免越权。
 */
@RestController
@RequestMapping("/user")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    /** 查询当前用户的资料。 */
    @GetMapping("/me")
    public ApiResponse<UserVO> me() {
        return ApiResponse.success(userService.me(UserContext.get()));
    }

    /** 部分更新当前用户的资料（仅 request 中非 null 字段被覆盖）。 */
    @PutMapping("/me")
    public ApiResponse<UserVO> update(@RequestBody UpdateUserRequest request) {
        return ApiResponse.success(userService.update(UserContext.get(), request));
    }
}
