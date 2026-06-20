package com.levionyx.vitalis.controller;

import com.levionyx.vitalis.common.ApiResult;
import com.levionyx.vitalis.common.BizException;
import com.levionyx.vitalis.common.ErrorCode;
import com.levionyx.vitalis.dto.UserResponse;
import com.levionyx.vitalis.dto.me.UpdateProfileRequest;
import com.levionyx.vitalis.dto.me.VerifyPasswordRequest;
import com.levionyx.vitalis.security.CurrentUser;
import com.levionyx.vitalis.service.FileStorageService;
import com.levionyx.vitalis.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;

/**
 * 「我的」相关端点(API.md 第 2 节)。
 *
 * <p>全部在 {@code /api/**} 下,被 {@code AuthInterceptor} 拦截,
 * 通过 {@link CurrentUser#id()} 取当前登录用户。
 */
@RestController
@RequestMapping("/api/me")
@RequiredArgsConstructor
public class MeController {

    private final UserService userService;
    private final FileStorageService fileStorageService;

    /**
     * 2.1 获取当前用户。
     */
    @GetMapping
    public ApiResult<UserResponse> me() {
        return ApiResult.ok(userService.getProfile(CurrentUser.id()));
    }

    /**
     * 2.2 修改资料。
     *
     * <p>支持在同一请求里**任意组合**:
     * <ul>
     *   <li>改昵称({@code nickname})</li>
     *   <li>改密码({@code password} + {@code oldPassword})</li>
     * </ul>
     * 头像改用 {@code POST /me/avatar} 单独上传。
     */
    @PutMapping
    public ApiResult<UserResponse> updateProfile(@Valid @RequestBody UpdateProfileRequest req) {
        String userId = CurrentUser.id();

        boolean hasProfileChange = req.getNickname() != null;
        boolean hasPasswordChange = req.getPassword() != null;

        if (!hasProfileChange && !hasPasswordChange) {
            throw new BizException(ErrorCode.BAD_REQUEST, "至少传一个字段");
        }

        if (hasProfileChange) {
            userService.updateProfile(userId, req.getNickname(), null);
        }
        if (hasPasswordChange) {
            if (req.getOldPassword() == null) {
                throw new BizException(ErrorCode.BAD_REQUEST, "改密码时必须传 oldPassword");
            }
            userService.changePassword(userId, req.getOldPassword(), req.getPassword());
        }

        return ApiResult.ok(userService.getProfile(userId));
    }

    /**
     * 2.3 校验密码。
     */
    @PostMapping("/verify-password")
    public ApiResult<Map<String, Boolean>> verifyPassword(@Valid @RequestBody VerifyPasswordRequest req) {
        boolean ok = userService.verifyPassword(CurrentUser.id(), req.getPassword());
        return ApiResult.ok(Map.of("ok", ok));
    }

    /**
     * 上传头像(替代 base64 存数据库的方案)。
     *
     * <p>multipart/form-data,字段名 {@code file}。
     * 流程:压缩后的图片 → 存到本地磁盘 → 写库 → 返回新用户档案。
     */
    @PostMapping("/avatar")
    public ApiResult<UserResponse> uploadAvatar(@RequestParam("file") MultipartFile file) {
        String userId = CurrentUser.id();
        String url = fileStorageService.saveAvatar(userId, file);
        userService.updateProfile(userId, null, url);
        return ApiResult.ok(userService.getProfile(userId));
    }

    /**
     * 删除头像(把 avatar 字段清空 + 删掉磁盘文件)。
     */
    @DeleteMapping("/avatar")
    public ApiResult<UserResponse> deleteAvatar() {
        String userId = CurrentUser.id();
        fileStorageService.deleteAvatar(userId);
        userService.updateProfile(userId, null, "");   // 清空字段
        return ApiResult.ok(userService.getProfile(userId));
    }
}
