package com.levionyx.vitalis.common;

import lombok.Getter;

/**
 * 业务错误码。
 *
 * <p>与 API.md 第 0 节 "业务错误码" 一一对应,前端据此判断失败原因。
 * 0 表示成功,其他值为业务失败。
 */
@Getter
public enum ErrorCode {

    SUCCESS(0, "ok"),

    // 4xxxx: 客户端错误
    BAD_REQUEST(40001, "参数校验失败"),
    UNAUTHORIZED(40100, "未登录或 token 失效"),
    FORBIDDEN(40300, "无权操作"),
    NOT_FOUND(40400, "资源不存在"),
    CONFLICT(40900, "资源冲突"),

    // 5xxxx: 服务端错误
    INTERNAL_ERROR(50000, "服务器内部错误");

    private final int code;
    private final String defaultMessage;

    ErrorCode(int code, String defaultMessage) {
        this.code = code;
        this.defaultMessage = defaultMessage;
    }
}
