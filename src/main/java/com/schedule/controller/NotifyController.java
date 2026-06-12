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

@RestController
@RequestMapping("/notify")
@RequiredArgsConstructor
public class NotifyController {

    private final NotifyService notifyService;

    @PostMapping("/subscribe")
    public ApiResponse<SubscribeVO> subscribe(@RequestBody @Valid SubscribeRequest request) {
        return ApiResponse.success(notifyService.subscribe(UserContext.get(), request));
    }
}
