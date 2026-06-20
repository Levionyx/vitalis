package com.levionyx.vitalis.common;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;

/**
 * 统一响应结构,与 API.md 第 0 节 "通用响应结构" 一致。
 *
 * <pre>
 * { "code": 0, "data": <T>, "message": "ok" }
 * </pre>
 *
 * <p>data 为 null 时不序列化进 JSON,响应更干净。
 */
@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ApiResult<T> {

    private int code;
    private T data;
    private String message;

    private ApiResult(int code, T data, String message) {
        this.code = code;
        this.data = data;
        this.message = message;
    }

    /* ========== 成功 ========== */

    public static <T> ApiResult<T> ok() {
        return new ApiResult<>(ErrorCode.SUCCESS.getCode(), null, ErrorCode.SUCCESS.getDefaultMessage());
    }

    public static <T> ApiResult<T> ok(T data) {
        return new ApiResult<>(ErrorCode.SUCCESS.getCode(), data, ErrorCode.SUCCESS.getDefaultMessage());
    }

    /* ========== 失败 ========== */

    public static <T> ApiResult<T> fail(ErrorCode ec) {
        return new ApiResult<>(ec.getCode(), null, ec.getDefaultMessage());
    }

    public static <T> ApiResult<T> fail(ErrorCode ec, String message) {
        return new ApiResult<>(ec.getCode(), null, message);
    }

    public static <T> ApiResult<T> fail(int code, String message) {
        return new ApiResult<>(code, null, message);
    }
}
