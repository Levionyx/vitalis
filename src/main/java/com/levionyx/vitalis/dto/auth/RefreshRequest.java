package com.levionyx.vitalis.dto.auth;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * POST /api/auth/refresh 请求体。
 */
@Data
public class RefreshRequest {

    @NotBlank(message = "refreshToken 不能为空")
    private String refreshToken;
}
