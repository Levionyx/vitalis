package com.levionyx.vitalis.security;

import com.levionyx.vitalis.common.BizException;
import com.levionyx.vitalis.common.ErrorCode;
import com.levionyx.vitalis.config.JwtProperties;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.util.Base64;
import java.util.Date;

/**
 * JWT 签发 / 解析 / 校验。
 *
 * <p>claim 约定:
 * <ul>
 *   <li>{@code sub}      — userId</li>
 *   <li>{@code typ}      — "access" 或 "refresh"</li>
 *   <li>{@code nick}     — 昵称(access token 用,刷新接口不用)</li>
 *   <li>{@code iss}      — 签发者(从 {@link JwtProperties#getIssuer()})</li>
 *   <li>{@code iat/exp}  — 标准时间字段</li>
 * </ul>
 *
 * <p>调用方拿不到密钥:密钥只在本类内部使用,通过 {@link Keys#hmacShaKeyFor(byte[])}
 * 包装为 {@link SecretKey}。
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class JwtUtil {

    /** access token 标识,放在 claim.typ 里 */
    public static final String TYPE_ACCESS = "access";
    /** refresh token 标识,放在 claim.typ 里 */
    public static final String TYPE_REFRESH = "refresh";

    private final JwtProperties props;
    private SecretKey signingKey;

    /**
     * 启动时把 base64 密钥解码为字节数组,生成 HMAC-SHA256 签名 key。
     */
    @PostConstruct
    void init() {
        byte[] keyBytes = Base64.getDecoder().decode(props.getSecret());
        if (keyBytes.length < 32) {
            throw new IllegalStateException(
                    "JWT secret must be at least 256 bits (32 bytes) after base64 decoding, got "
                            + (keyBytes.length * 8) + " bits");
        }
        this.signingKey = Keys.hmacShaKeyFor(keyBytes);
        log.info("JwtUtil initialized, issuer={}, accessTTL={}min, refreshTTL={}d",
                props.getIssuer(), props.getAccessTokenTtlMinutes(), props.getRefreshTokenTtlDays());
    }

    /* ========== 签发 ========== */

    /**
     * 签发 access token。claims: sub=userId, typ=access, nick=nickname。
     */
    public String generateAccessToken(String userId, String nickname) {
        long ttlMs = props.getAccessTokenTtlMinutes() * 60_000L;
        return buildToken(userId, TYPE_ACCESS, ttlMs)
                .claim("nick", nickname)
                .compact();
    }

    /**
     * 签发 refresh token。claims: sub=userId, typ=refresh。
     * 不带昵称 — 刷新接口不需要重新拿昵称。
     */
    public String generateRefreshToken(String userId) {
        long ttlMs = props.getRefreshTokenTtlDays() * 24L * 60L * 60_000L;
        return buildToken(userId, TYPE_REFRESH, ttlMs).compact();
    }

    /* ========== 解析 + 校验 ========== */

    /**
     * 解析并校验 token。校验失败一律抛 {@link BizException}(40100),
     * 调用方无需关心 token 异常类型(过期 / 篡改 / 类型错)。
     *
     * @param token         原始 token 字符串
     * @param expectedType  期望的 token 类型,传 {@link #TYPE_ACCESS} 或 {@link #TYPE_REFRESH}
     * @return 解码后的 claims
     */
    public Claims parseAndValidate(String token, String expectedType) {
        try {
            Claims claims = Jwts.parser()
                    .verifyWith(signingKey)
                    .requireIssuer(props.getIssuer())
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();

            String actualType = claims.get("typ", String.class);
            if (!expectedType.equals(actualType)) {
                throw new BizException(ErrorCode.UNAUTHORIZED,
                        "token 类型错误,期望 " + expectedType + " 实际 " + actualType);
            }
            return claims;
        } catch (ExpiredJwtException e) {
            throw new BizException(ErrorCode.UNAUTHORIZED, "token 已过期");
        } catch (JwtException | IllegalArgumentException e) {
            log.warn("JWT 解析失败: {}", e.getMessage());
            throw new BizException(ErrorCode.UNAUTHORIZED, "token 无效");
        }
    }

    /* ========== helpers ========== */

    private io.jsonwebtoken.JwtBuilder buildToken(String userId, String type, long ttlMs) {
        Date now = new Date();
        return Jwts.builder()
                .subject(userId)
                .claim("typ", type)
                .issuer(props.getIssuer())
                .issuedAt(now)
                .expiration(new Date(now.getTime() + ttlMs))
                .signWith(signingKey, Jwts.SIG.HS256);
    }
}
