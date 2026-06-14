package com.schedule.common.exception;

import com.schedule.common.enums.ErrorCode;
import com.schedule.common.result.ApiResponse;
import jakarta.validation.ConstraintViolationException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * 全局异常处理：把 Controller 抛出的异常翻译成统一 {@link ApiResponse}。
 *
 * <p>处理优先级（Spring 按异常类型最具体匹配）：
 * <ol>
 *   <li>{@link BizException} —— 业务错误，直接下发 code/message。</li>
 *   <li>{@link MethodArgumentNotValidException} —— @Valid 校验失败，取第一个字段错误展示。</li>
 *   <li>{@link ConstraintViolationException} —— 方法参数级别校验失败。</li>
 *   <li>{@link Exception} —— 兜底，写日志 + 返回 INTERNAL。</li>
 * </ol>
 *
 * <p>HTTP 状态码统一 200，错误信息全部走 body 里的 code，前端按 code 判断。
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    /** 业务异常：直接下发 code 与 message。 */
    @ExceptionHandler(BizException.class)
    public ApiResponse<Void> handleBiz(BizException e) {
        return ApiResponse.error(e.getCode(), e.getMessage());
    }

    /** @Valid 校验失败（@RequestBody）：只展示第一个字段错误，避免一次性堆叠太多。 */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ApiResponse<Void> handleValid(MethodArgumentNotValidException e) {
        String message = e.getBindingResult().getFieldErrors().stream()
            .findFirst()
            .map(field -> field.getField() + ": " + field.getDefaultMessage())
            .orElse(ErrorCode.BAD_REQUEST.message);
        return ApiResponse.error(ErrorCode.BAD_REQUEST.code, message);
    }

    /** 方法参数级校验失败（@PathVariable / @RequestParam 上的约束）。 */
    @ExceptionHandler(ConstraintViolationException.class)
    public ApiResponse<Void> handleConstraint(ConstraintViolationException e) {
        return ApiResponse.error(ErrorCode.BAD_REQUEST.code, e.getMessage());
    }

    /** 兜底分支：写完整堆栈到日志，前端只看见通用错误，避免内部细节泄露。 */
    @ExceptionHandler(Exception.class)
    public ApiResponse<Void> handleAny(Exception e) {
        log.error("unhandled error", e);
        return ApiResponse.error(ErrorCode.INTERNAL.code, ErrorCode.INTERNAL.message);
    }
}
