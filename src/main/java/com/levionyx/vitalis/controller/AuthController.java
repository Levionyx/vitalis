package com.levionyx.vitalis.controller;

import com.levionyx.vitalis.common.ApiResult;
import com.levionyx.vitalis.dto.AuthResponse;
import com.levionyx.vitalis.dto.auth.LoginRequest;
import com.levionyx.vitalis.dto.auth.RefreshRequest;
import com.levionyx.vitalis.dto.auth.RegisterRequest;
import com.levionyx.vitalis.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 鉴权相关端点(API.md 第 1 节)。
 *
 * <p>所有路径在 {@code /api/auth/**} 下,被 {@code WebMvcConfig} 排除鉴权拦截。
 */
@Slf4j
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final UserService userService;

    /**
     * 1.1 注册 — 创建用户档案并自动登录。
     */
    @PostMapping("/register")
    public ApiResult<AuthResponse> register(@Valid @RequestBody RegisterRequest req) {
        log.info("register nickname={}", req.getNickname());
        return ApiResult.ok(userService.register(req));
    }

    /**
     * 1.2 登录。
     */
    @PostMapping("/login")
    public ApiResult<AuthResponse> login(@Valid @RequestBody LoginRequest req) {
        log.info("login nickname={}", req.getNickname());
        return ApiResult.ok(userService.login(req));
    }

    /**
     * 1.3 登出。
     *
     * <p>当前实现:无状态 token,前端丢弃即可。
     * 进阶:把当前 token 的 jti 写 Redis 黑名单(用 TTL = 剩余有效时间),
     * 然后在 {@code AuthInterceptor} 里查黑名单。
     */
    @PostMapping("/logout")
    public ApiResult<Void> logout() {
        log.info("logout");
        return ApiResult.ok();
    }

    /**
     * 1.4 刷新 token — 用 refreshToken 换新的 accessToken + refreshToken。
     */
    @PostMapping("/refresh")
    public ApiResult<AuthResponse> refresh(@Valid @RequestBody RefreshRequest req) {
        return ApiResult.ok(userService.refresh(req.getRefreshToken()));
    }
}
