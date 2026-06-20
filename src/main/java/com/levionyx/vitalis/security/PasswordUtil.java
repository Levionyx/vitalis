package com.levionyx.vitalis.security;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/**
 * 密码摘要工具。
 *
 * <p>SQL.md 1.1 规定 password_hash 为 {@code SHA-256 hex}。
 * 64 位 hex 字符串 = 32 字节 = 256 位。
 *
 * <p>无盐:这是一个有意识的简化(API.md 注释也只写 SHA-256),
 * 适合单用户本地存储场景。多用户生产场景应换 BCrypt/Argon2 + 唯一盐。
 */
public final class PasswordUtil {

    private PasswordUtil() {}

    public static String sha256Hex(String raw) {
        if (raw == null) {
            throw new IllegalArgumentException("password is null");
        }
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] digest = md.digest(raw.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder(64);
            for (byte b : digest) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            // SHA-256 是 JRE 强制要求实现的算法,不可能发生
            throw new IllegalStateException("SHA-256 not available", e);
        }
    }
}
