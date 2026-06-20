package com.levionyx.vitalis.dto.auth;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * POST /api/auth/login 请求体。
 */
@Data
public class LoginRequest {

    @NotBlank(message = "昵称不能为空")
    private String nickname;

    @NotBlank(message = "密码不能为空")
    private String password;
}
