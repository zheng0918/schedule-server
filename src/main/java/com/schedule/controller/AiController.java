package com.schedule.controller;

import com.schedule.common.result.ApiResponse;
import com.schedule.common.util.UserContext;
import com.schedule.dto.AiApplyRequest;
import com.schedule.dto.AiParseRequest;
import com.schedule.service.AiService;
import com.schedule.vo.AiApplyVO;
import com.schedule.vo.AiParseVO;
import com.schedule.vo.AiUndoVO;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/ai")
@RequiredArgsConstructor
public class AiController {

    private final AiService aiService;

    @PostMapping("/parse")
    public ApiResponse<AiParseVO> parse(@RequestBody AiParseRequest request) {
        return ApiResponse.success(aiService.parse(UserContext.get(), request.text()));
    }

    @PostMapping("/apply")
    public ApiResponse<AiApplyVO> apply(@RequestBody AiApplyRequest request) {
        return ApiResponse.success(aiService.apply(UserContext.get(), request));
    }

    @PostMapping("/undo")
    public ApiResponse<AiUndoVO> undo() {
        return ApiResponse.success(aiService.undo(UserContext.get()));
    }
}
