package com.levionyx.vitalis.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 用户实体,对应 users 表。
 *
 * <p>字段命名与 SQL.md 第 1 节保持一致,
 * MyBatis 通过 {@code map-underscore-to-camel-case} 自动把
 * {@code password_hash → passwordHash}。
 *
 * <p>{@link #passwordHash} 上加 {@link JsonIgnore} 兜底,
 * 即便被意外序列化到响应中也不会泄露给前端。
 */
@Data
public class User {

    /** 用户 ID(主键,字符串格式:{prefix}-{ts}-{rand6}) */
    private String id;

    /** 昵称(全局唯一) */
    private String nickname;

    /** SHA-256 hex 摘要,共 64 字符 */
    @JsonIgnore
    private String passwordHash;

    /** 头像(base64 或 URL) */
    private String avatar;

    /** 创建时间(UTC) */
    private LocalDateTime createdAt;

    /** 更新时间(UTC) */
    private LocalDateTime updatedAt;
}
