package com.levionyx.vitalis.common;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.validation.BindException;
import org.springframework.validation.FieldError;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.util.stream.Collectors;

/**
 * 全局异常处理。
 *
 * <p>所有 Controller 抛出的异常最终都被本类拦截并转成
 * {@link ApiResult} 返回,保证响应格式统一。
 *
 * <p>HTTP 状态码策略:业务异常用对应 HTTP 码(401/403/404/409),
 * 兜底用 500。
 */
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * 业务异常 — 用对应 HTTP 状态码 + 业务 code。
     */
    @ExceptionHandler(BizException.class)
    public ResponseEntity<ApiResult<Void>> handleBiz(BizException ex) {
        log.warn("BizException code={} message={}", ex.getCode(), ex.getMessage());
        HttpStatus status = mapToHttpStatus(ex.getCode());
        return ResponseEntity.status(status).body(ApiResult.fail(ex.getCode(), ex.getMessage()));
    }

    /**
     * @Valid 校验失败(POST body 绑定)。
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiResult<Void>> handleValid(MethodArgumentNotValidException ex) {
        String msg = ex.getBindingResult().getFieldErrors().stream()
                .map(this::formatFieldError)
                .collect(Collectors.joining("; "));
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(ApiResult.fail(ErrorCode.BAD_REQUEST, msg));
    }

    /**
     * form / query 参数绑定失败。
     */
    @ExceptionHandler(BindException.class)
    public ResponseEntity<ApiResult<Void>> handleBind(BindException ex) {
        String msg = ex.getBindingResult().getFieldErrors().stream()
                .map(this::formatFieldError)
                .collect(Collectors.joining("; "));
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(ApiResult.fail(ErrorCode.BAD_REQUEST, msg));
    }

    /**
     * 兜底 — 所有未捕获异常。
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResult<Void>> handleAny(Exception ex) {
        log.error("Unhandled exception", ex);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ApiResult.fail(ErrorCode.INTERNAL_ERROR, "服务器内部错误"));
    }

    /**
     * 405 —— 路径存在但 method 不对(例如浏览器把 PUT 重试成 GET)。
     */
    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<ApiResult<Void>> handleMethodNotSupported(HttpRequestMethodNotSupportedException ex) {
        log.warn("Method not supported: {}", ex.getMessage());
        return ResponseEntity.status(HttpStatus.METHOD_NOT_ALLOWED)
                .body(ApiResult.fail(40001, "HTTP 方法不被允许: " + ex.getMethod()));
    }

    /**
     * 400 —— 缺少必需的请求参数(例如 date)。
     */
    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ResponseEntity<ApiResult<Void>> handleMissingParam(MissingServletRequestParameterException ex) {
        log.warn("Missing parameter: {}", ex.getMessage());
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(ApiResult.fail(ErrorCode.BAD_REQUEST, "缺少必需参数: " + ex.getParameterName()));
    }

    /**
     * 409 —— 数据库唯一约束冲突(例如并发打卡同一药物同一天)。
     *
     * <p>典型场景:用户快速点击两次 toggle,
     * 两个请求并发进入,都看到"无日志"→ 都尝试 INSERT →
     * 第2 个被唯一索引 (medication_id, log_date) 拦截。
     */
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ApiResult<Void>> handleDataIntegrity(DataIntegrityViolationException ex) {
        log.warn("Data integrity violation: {}", ex.getMostSpecificCause().getMessage());
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(ApiResult.fail(ErrorCode.CONFLICT, "操作冲突,请刷新后重试"));
    }

    /**
     * 静态资源 404 —— 主要是浏览器自动请求 favicon.ico。
     * 不计入错误日志,降级为 404 ApiResult。
     */
    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<ApiResult<Void>> handleNoResource(NoResourceFoundException ex) {
        // 静默处理,不刷 ERROR 日志
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(ApiResult.fail(ErrorCode.NOT_FOUND, "资源不存在"));
    }

    /* ========== helpers ========== */

    private String formatFieldError(FieldError fe) {
        return fe.getField() + ": " + fe.getDefaultMessage();
    }

    /**
     * 业务 code → HTTP 状态码映射。
     * 与 API.md 第 0 节 "HTTP 状态码" 一致。
     */
    private HttpStatus mapToHttpStatus(int code) {
        return switch (code) {
            case 40001 -> HttpStatus.BAD_REQUEST;
            case 40100 -> HttpStatus.UNAUTHORIZED;
            case 40300 -> HttpStatus.FORBIDDEN;
            case 40400 -> HttpStatus.NOT_FOUND;
            case 40900 -> HttpStatus.CONFLICT;
            default -> HttpStatus.INTERNAL_SERVER_ERROR;
        };
    }
}
