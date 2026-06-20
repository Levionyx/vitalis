package com.levionyx.vitalis.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * 绑定 application.yaml 中 app.jwt.* 配置。
 *
 * <p>kebab-case → camelCase 映射:
 * <ul>
 *   <li>access-token-ttl-minutes → accessTokenTtlMinutes</li>
 *   <li>refresh-token-ttl-days   → refreshTokenTtlDays</li>
 * </ul>
 */
@Data
@Component
@ConfigurationProperties(prefix = "app.jwt")
public class JwtProperties {

    /** base64 编码的 HMAC 密钥(解码后 ≥ 256 位) */
    private String secret;

    /** accessToken 有效期,单位:分钟 */
    private long accessTokenTtlMinutes = 30;

    /** refreshToken 有效期,单位:天 */
    private long refreshTokenTtlDays = 30;

    /** 签发者(写到 JWT 的 iss 字段) */
    private String issuer = "vitalis-api";
}
