package com.levionyx.vitalis.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 鉴权相关接口的出参,统一为:
 * <pre>
 * { "user": UserResponse, "accessToken", "refreshToken" }
 * </pre>
 * 与 API.md 1.1 / 1.2 / 1.4 一致。
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class AuthResponse {

    private UserResponse user;
    private String accessToken;
    private String refreshToken;
}
