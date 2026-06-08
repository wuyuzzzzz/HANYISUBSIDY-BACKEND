package com.xunyue.hanyi.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.Map;

/**
 * JWT（JSON Web Token）令牌工具类。
 * <p>
 * 用户登录成功后，AuthService 调用本类生成 token 返回给前端；
 * 前端后续请求在 Header 中携带 {@code Authorization: Bearer <token>}，
 * 由 {@link JwtAuthFilter} 调用 {@link #parseToken(String)} 解析出用户身份。
 * </p>
 * <p>
 * 密钥和过期时间从 application.yml 的 jwt.secret、jwt.expiration 读取。
 * </p>
 */
@Component
public class JwtUtil {
    /** HMAC 签名密钥，用于生成和验证 token */
    private final SecretKey key;
    /** token 有效时长（毫秒），过期后需重新登录 */
    private final long expiration;

    /**
     * 从配置文件注入 JWT 密钥和过期时间。
     *
     * @param secret     签名密钥字符串（需足够长以满足 HMAC 要求）
     * @param expiration 过期时间，单位毫秒
     */
    public JwtUtil(@Value("${jwt.secret}") String secret,
                   @Value("${jwt.expiration}") long expiration) {
        this.key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        this.expiration = expiration;
    }

    /**
     * 登录成功后生成 JWT 令牌。
     * token 载荷中包含 userId、username、role，供过滤器还原当前用户。
     *
     * @param userId   用户主键
     * @param username 登录账号
     * @param roleCode 角色编码，如 STUDENT、COUNSELOR、ADMIN
     * @return 签好名的 JWT 字符串
     */
    public String generateToken(Long userId, String username, String roleCode) {
        return Jwts.builder()
                .claims(Map.of("userId", userId, "username", username, "role", roleCode))
                .subject(username)
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + expiration))
                .signWith(key)
                .compact();
    }

    /**
     * 解析并验证 JWT 令牌，取出其中的 Claims（载荷）。
     * 签名无效或已过期时会抛出异常，由过滤器捕获并视为未登录。
     *
     * @param token 前端传来的 JWT 字符串（不含 "Bearer " 前缀）
     * @return 解析后的 Claims，可通过 get("userId") 等方式取值
     */
    public Claims parseToken(String token) {
        return Jwts.parser()
                .verifyWith(key)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }
}
