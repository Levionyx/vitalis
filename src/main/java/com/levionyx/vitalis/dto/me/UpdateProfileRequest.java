package com.levionyx.vitalis.dto.me;

import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * PUT /api/me 请求体。
 *
 * <p>至少传一个字段,空字段被忽略(由 Service 校验)。
 * 改密码通过 {@code password} 字段触发,要求同时提供 {@code oldPassword}。
 * <strong>头像改用 POST /me/avatar 单独上传,不在此处处理。</strong>
 */
@Data
public class UpdateProfileRequest {

    @Size(min = 1, max = 20, message = "昵称长度需在 1-20 之间")
    private String nickname;

    /** 新密码(可选,≥4 位) */
    @Size(min = 4, message = "新密码至少 4 位")
    private String password;

    /** 原密码,改密码时必填 */
    private String oldPassword;
}
