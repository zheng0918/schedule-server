package com.schedule.common.result;

import lombok.Getter;

/**
 * 统一响应体：所有 HTTP 接口都返回 {@code ApiResponse<T>}。
 *
 * <p>HTTP 状态码统一 200，业务结果由 {@code code} 字段表达：
 * <ul>
 *   <li>{@code code = 0} → 成功，{@code data} 为业务数据</li>
 *   <li>{@code code != 0} → 失败，{@code message} 为可展示文案，{@code data} 为 null</li>
 * </ul>
 *
 * <p>失败情况由 {@link com.schedule.common.exception.GlobalExceptionHandler} 统一组装。
 *
 * @param <T> 成功时 data 的类型
 */
@Getter
public class ApiResponse<T> {

    /** 业务码：0 表示成功；其它见 {@link com.schedule.common.enums.ErrorCode}。 */
    private int code;

    /** 可展示文案。成功时固定为 "ok"。 */
    private String message;

    /** 业务数据。失败时为 null。 */
    private T data;

    /** 构造成功响应。 */
    public static <T> ApiResponse<T> success(T data) {
        ApiResponse<T> response = new ApiResponse<>();
        response.code = 0;
        response.message = "ok";
        response.data = data;
        return response;
    }

    /** 构造失败响应。data 始终为 null。 */
    public static <T> ApiResponse<T> error(int code, String message) {
        ApiResponse<T> response = new ApiResponse<>();
        response.code = code;
        response.message = message;
        return response;
    }

}
