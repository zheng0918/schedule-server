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

/**
 * AI 排课接口（路径前缀 {@code /api/ai}）。
 *
 * <p>三段式：parse 拿到草稿 → 前端编辑 → apply 落库 → undo 兜底回滚。
 * undo 依赖 Redis 中的 7 天快照，超期或 Redis 不可用都会返回 SNAPSHOT_EXPIRED。
 */
@RestController
@RequestMapping("/ai")
@RequiredArgsConstructor
public class AiController {

    private final AiService aiService;

    /** 解析用户文字描述，返回结构化课表草稿（仅返回，不落库）。 */
    @PostMapping("/parse")
    public ApiResponse<AiParseVO> parse(@RequestBody AiParseRequest request) {
        return ApiResponse.success(aiService.parse(UserContext.get(), request.text()));
    }

    /** 应用解析结果：把 items 落到 schedule 表，新 campus/klass 一并创建。 */
    @PostMapping("/apply")
    public ApiResponse<AiApplyVO> apply(@RequestBody AiApplyRequest request) {
        return ApiResponse.success(aiService.apply(UserContext.get(), request));
    }

    /** 撤销上一次 apply：从 Redis 快照恢复用户课表。 */
    @PostMapping("/undo")
    public ApiResponse<AiUndoVO> undo() {
        return ApiResponse.success(aiService.undo(UserContext.get()));
    }
}
