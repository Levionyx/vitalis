package com.levionyx.vitalis.security;

import com.levionyx.vitalis.common.BizException;
import com.levionyx.vitalis.common.ErrorCode;
import org.springframework.web.context.request.RequestAttributes;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

/**
 * 当前登录用户工具。
 *
 * <p>从 {@link RequestContextHolder} 取 {@link AuthInterceptor#ATTR_UID}。
 * 拦截器保证了"业务 Controller 被调用时一定有 uid",
 * 否则视为未登录,抛 40100。
 *
 * <p>用法:
 * <pre>
 * String uid = CurrentUser.id();
 * userService.getProfile(uid);
 * </pre>
 */
public final class CurrentUser {

    private CurrentUser() {}

    public static String id() {
        RequestAttributes attrs = RequestContextHolder.getRequestAttributes();
        if (!(attrs instanceof ServletRequestAttributes sra)) {
            throw new BizException(ErrorCode.UNAUTHORIZED, "无请求上下文");
        }
        Object uid = sra.getRequest().getAttribute(AuthInterceptor.ATTR_UID);
        if (uid == null) {
            throw new BizException(ErrorCode.UNAUTHORIZED, "未登录");
        }
        return (String) uid;
    }
}
