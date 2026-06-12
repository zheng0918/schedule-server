package com.schedule.common.exception;

import com.schedule.common.enums.ErrorCode;
import lombok.Getter;

@Getter
public class BizException extends RuntimeException {

    private final int code;

    public BizException(ErrorCode errorCode) {
        super(errorCode.message);
        this.code = errorCode.code;
    }

    public BizException(ErrorCode errorCode, String detail) {
        super(errorCode.message + ": " + detail);
        this.code = errorCode.code;
    }

}
