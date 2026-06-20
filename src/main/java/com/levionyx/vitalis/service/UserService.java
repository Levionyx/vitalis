package com.levionyx.vitalis.service;

import com.levionyx.vitalis.common.BizException;
import com.levionyx.vitalis.common.ErrorCode;
import com.levionyx.vitalis.dto.AuthResponse;
import com.levionyx.vitalis.dto.UserResponse;
import com.levionyx.vitalis.dto.auth.LoginRequest;
import com.levionyx.vitalis.dto.auth.RegisterRequest;
import com.levionyx.vitalis.entity.User;
import com.levionyx.vitalis.mapper.UserMapper;
import com.levionyx.vitalis.security.JwtUtil;
import com.levionyx.vitalis.security.PasswordUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.concurrent.ThreadLocalRandom;

/**
 * 用户业务逻辑。
 *
 * <p>登录 / 注册 / 刷新 / 修改资料都走这里,所有抛出的 {@link BizException}
 * 都会被 {@code GlobalExceptionHandler} 转成 ApiResult。
 */
@Service
@RequiredArgsConstructor
public class UserService {

    private final UserMapper userMapper;
    private final JwtUtil jwtUtil;

    /* ========== 注册 / 登录 ========== */

    /**
     * 注册。流程: 查重 → 哈希密码 → 生成 ID → 写库 → 签发双 token。
     */
    public AuthResponse register(RegisterRequest req) {
        if (userMapper.findByNickname(req.getNickname()) != null) {
            throw new BizException(ErrorCode.CONFLICT, "昵称已被占用");
        }

        User u = new User();
        u.setId(generateId("user"));
        u.setNickname(req.getNickname());
        u.setPasswordHash(PasswordUtil.sha256Hex(req.getPassword()));
        u.setAvatar(req.getAvatar());
        LocalDateTime now = LocalDateTime.now();
        u.setCreatedAt(now);
        u.setUpdatedAt(now);

        userMapper.insert(u);

        return buildAuthResponse(u);
    }

    /**
     * 登录。统一返回 40100,避免泄露"用户不存在"信息(防爆破)。
     */
    public AuthResponse login(LoginRequest req) {
        User u = userMapper.findByNickname(req.getNickname());
        if (u == null) {
            throw new BizException(ErrorCode.UNAUTHORIZED, "昵称或密码错误");
        }
        if (!u.getPasswordHash().equals(PasswordUtil.sha256Hex(req.getPassword()))) {
            throw new BizException(ErrorCode.UNAUTHORIZED, "昵称或密码错误");
        }
        return buildAuthResponse(u);
    }

    /**
     * 刷新 token。校验 refreshToken 合法性,重新签发双 token。
     */
    public AuthResponse refresh(String refreshToken) {
        String userId = jwtUtil.parseAndValidate(refreshToken, JwtUtil.TYPE_REFRESH).getSubject();
        User u = userMapper.findById(userId);
        if (u == null) {
            throw new BizException(ErrorCode.UNAUTHORIZED, "用户已不存在");
        }
        return buildAuthResponse(u);
    }

    /* ========== 资料查询 / 修改 ========== */

    public UserResponse getProfile(String userId) {
        User u = userMapper.findById(userId);
        if (u == null) {
            throw new BizException(ErrorCode.NOT_FOUND, "用户不存在");
        }
        return UserResponse.from(u);
    }

    /**
     * 修改昵称 / 头像(密码单独走 {@link #changePassword})。
     */
    public UserResponse updateProfile(String userId, String newNickname, String newAvatar) {
        if (newNickname == null && newAvatar == null) {
            throw new BizException(ErrorCode.BAD_REQUEST, "至少传一个字段");
        }
        // 昵称非空时查重
        if (newNickname != null && !newNickname.isBlank()) {
            User exist = userMapper.findByNickname(newNickname);
            if (exist != null && !exist.getId().equals(userId)) {
                throw new BizException(ErrorCode.CONFLICT, "昵称已被占用");
            }
        }
        User u = new User();
        u.setId(userId);
        u.setNickname(newNickname);
        u.setAvatar(newAvatar);
        userMapper.updateProfile(u);
        return getProfile(userId);
    }

    /**
     * 改密码。{@code verifyPassword} 用于敏感操作二次校验。
     */
    public void changePassword(String userId, String oldPwd, String newPwd) {
        User u = userMapper.findById(userId);
        if (u == null) {
            throw new BizException(ErrorCode.NOT_FOUND, "用户不存在");
        }
        if (!u.getPasswordHash().equals(PasswordUtil.sha256Hex(oldPwd))) {
            throw new BizException(ErrorCode.UNAUTHORIZED, "原密码错误");
        }
        if (oldPwd.equals(newPwd)) {
            throw new BizException(ErrorCode.BAD_REQUEST, "新密码不能与原密码相同");
        }
        userMapper.updatePassword(userId, PasswordUtil.sha256Hex(newPwd));
    }

    /**
     * 校验密码正确性,API.md 2.3 接口用。
     */
    public boolean verifyPassword(String userId, String rawPassword) {
        User u = userMapper.findById(userId);
        if (u == null) {
            return false;
        }
        return u.getPasswordHash().equals(PasswordUtil.sha256Hex(rawPassword));
    }

    /* ========== helpers ========== */

    private AuthResponse buildAuthResponse(User u) {
        UserResponse user = UserResponse.from(u);
        String access = jwtUtil.generateAccessToken(u.getId(), u.getNickname());
        String refresh = jwtUtil.generateRefreshToken(u.getId());
        return new AuthResponse(user, access, refresh);
    }

    /**
     * 生成 ID: {prefix}-{timestampMs}-{rand6}
     * 与前端 newId() 风格一致(见 SQL.md 第 0 节)。
     */
    private String generateId(String prefix) {
        long ts = System.currentTimeMillis();
        int rand = ThreadLocalRandom.current().nextInt(100_000, 1_000_000);
        return prefix + "-" + ts + "-" + rand;
    }
}
