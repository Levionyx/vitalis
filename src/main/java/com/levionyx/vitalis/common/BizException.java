package com.levionyx.vitalis.common;

import lombok.Getter;

/**
 * 业务异常。Service / Controller 抛出后,
 * 由 {@link GlobalExceptionHandler} 统一转成 {@link ApiResult} 返回。
 *
 * <p>用示例:
 * <pre>
 * if (user == null) throw new BizException(ErrorCode.NOT_FOUND, "用户不存在");
 * if (dup)       throw new BizException(ErrorCode.CONFLICT, "昵称已被占用");
 * </pre>
 */
@Getter
public class BizException extends RuntimeException {

    private final int code;

    public BizException(ErrorCode ec) {
        super(ec.getDefaultMessage());
        this.code = ec.getCode();
    }

    public BizException(ErrorCode ec, String message) {
        super(message);
        this.code = ec.getCode();
    }

    public BizException(int code, String message) {
        super(message);
        this.code = code;
    }
}
