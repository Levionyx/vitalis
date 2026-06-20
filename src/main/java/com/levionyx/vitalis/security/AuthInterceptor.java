package com.levionyx.vitalis.security;

import com.levionyx.vitalis.common.BizException;
import com.levionyx.vitalis.common.ErrorCode;
import io.jsonwebtoken.Claims;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * 鉴权拦截器。
 *
 * <p>逻辑:
 * <ol>
 *   <li>非 {@code /api/} 路径直接放行(留给静态资源、health 等)</li>
 *   <li>{@code /api/auth/**} 直接放行(注册 / 登录 / 刷新 token 不需要鉴权)</li>
 *   <li>其他路径必须带 {@code Authorization: Bearer <token>},
 *       解析 accessToken 成功后把 userId 写到 request attribute,
 *       后续 {@link CurrentUser} 可读取</li>
 *   <li>任何失败抛 {@link BizException}(40100),
 *       由 {@code GlobalExceptionHandler} 转 HTTP 401 + ApiResult</li>
 * </ol>
 */
@Component
@RequiredArgsConstructor
public class AuthInterceptor implements HandlerInterceptor {

    public static final String ATTR_UID = "uid";

    private static final String BEARER_PREFIX = "Bearer ";

    private final JwtUtil jwtUtil;

    @Override
    public boolean preHandle(HttpServletRequest request,
                             HttpServletResponse response,
                             Object handler) {
        // ① CORS 预检请求直接放行 —— 浏览器自动发,不带 Authorization
        //    如果拦截,所有跨域 PUT/DELETE 都会被卡死
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }

        String uri = request.getRequestURI();

        if (!uri.startsWith("/api/")) {
            return true;                       // 非 API 路径放行
        }
        if (uri.startsWith("/api/auth/")) {
            return true;                       // 鉴权端点放行
        }

        String authHeader = request.getHeader("Authorization");
        if (authHeader == null || !authHeader.startsWith(BEARER_PREFIX)) {
            throw new BizException(ErrorCode.UNAUTHORIZED, "缺少 Authorization 头");
        }
        String token = authHeader.substring(BEARER_PREFIX.length()).trim();
        if (token.isEmpty()) {
            throw new BizException(ErrorCode.UNAUTHORIZED, "Authorization 头格式错误");
        }

        Claims claims = jwtUtil.parseAndValidate(token, JwtUtil.TYPE_ACCESS);
        request.setAttribute(ATTR_UID, claims.getSubject());
        return true;
    }
}
