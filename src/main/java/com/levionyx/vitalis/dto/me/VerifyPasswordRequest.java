package com.levionyx.vitalis.dto.me;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * POST /api/me/verify-password 请求体。
 */
@Data
public class VerifyPasswordRequest {

    @NotBlank(message = "密码不能为空")
    private String password;
}
