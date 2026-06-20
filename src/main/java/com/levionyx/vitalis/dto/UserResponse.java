package com.levionyx.vitalis.dto;

import com.levionyx.vitalis.entity.User;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 用户档案出参,与 API.md 第 1.1 / 2.1 节一致:
 * <pre>
 * { "id", "nickname", "avatar", "createdAt" }
 * </pre>
 * <strong>绝不包含 passwordHash。</strong>
 */
@Data
public class UserResponse {

    private String id;
    private String nickname;
    private String avatar;
    private LocalDateTime createdAt;

    public static UserResponse from(User u) {
        UserResponse r = new UserResponse();
        r.id = u.getId();
        r.nickname = u.getNickname();
        r.avatar = u.getAvatar();
        r.createdAt = u.getCreatedAt();
        return r;
    }
}
