package com.schedule.controller;

import com.schedule.common.result.ApiResponse;
import com.schedule.common.util.UserContext;
import com.schedule.dto.SubscribeRequest;
import com.schedule.service.NotifyService;
import com.schedule.vo.SubscribeVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 订阅消息接口（路径前缀 {@code /api/notify}）。
 *
 * <p>前端调用 {@code wx.requestSubscribeMessage} 拿到用户同意后调本接口累加 quota；
 * 真正的发送由 {@code NotifyServiceImpl#scanAndSend()} 在每日 20:00 cron 中执行。
 */
@RestController
@RequestMapping("/notify")
@RequiredArgsConstructor
public class NotifyController {

    private final NotifyService notifyService;

    /**
     * 累加用户对某模板的剩余订阅次数。返回累加后的余额。
     */
    @PostMapping("/subscribe")
    public ApiResponse<SubscribeVO> subscribe(@RequestBody @Valid SubscribeRequest request) {
        return ApiResponse.success(notifyService.subscribe(UserContext.get(), request));
    }
}
