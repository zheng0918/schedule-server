package com.schedule.common.exception;

import com.schedule.common.enums.ErrorCode;
import lombok.Getter;

/**
 * 业务异常：所有 Service 层抛出的"可预期错误"都用这个。
 *
 * <p>由 {@link GlobalExceptionHandler} 捕获后翻译为 {@code ApiResponse.error}。
 * 非业务异常（NPE、未捕获的 RuntimeException）会落入 fallback 分支，
 * 统一返回 INTERNAL 错误码，避免把内部细节透露给前端。
 */
@Getter
public class BizException extends RuntimeException {

    /** 错误码（来自 {@link ErrorCode#code}）。 */
    private final int code;

    /** 仅使用枚举默认文案。 */
    public BizException(ErrorCode errorCode) {
        super(errorCode.message);
        this.code = errorCode.code;
    }

    /**
     * 在枚举默认文案后追加细节，便于前端 / 排查时定位。
     * 例：{@code new BizException(BAD_REQUEST, "结束时间必须晚于开始时间")}
     */
    public BizException(ErrorCode errorCode, String detail) {
        super(errorCode.message + ": " + detail);
        this.code = errorCode.code;
    }

}
