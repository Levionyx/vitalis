package com.levionyx.vitalis.dto.auth;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * POST /api/auth/register 请求体。
 */
@Data
public class RegisterRequest {

    @NotBlank(message = "昵称不能为空")
    @Size(min = 1, max = 20, message = "昵称长度需在 1-20 之间")
    private String nickname;

    @NotBlank(message = "密码不能为空")
    @Size(min = 4, message = "密码至少 4 位")
    private String password;

    /** 可选,base64 或 URL */
    private String avatar;
}
