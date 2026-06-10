package com.converter.security;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

/**
 * JWT 令牌工具类
 * <p>
 * 负责 JWT 的生成、解析和验证。
 * 使用 HMAC-SHA256 签名算法，密钥从配置文件读取。
 * </p>
 */
@Component
public class JwtTokenProvider {

    private static final Logger logger = LoggerFactory.getLogger(JwtTokenProvider.class);

    /** JWT 签名密钥 */
    private final SecretKey key;

    /** Token 有效期（毫秒） */
    private final long expirationMs;

    /**
     * 构造方法：从配置文件注入密钥和有效期
     *
     * @param jwtSecret     密钥字符串（application.properties 中 app.jwt.secret）
     * @param jwtExpiration 有效期毫秒数（application.properties 中 app.jwt.expiration）
     */
    public JwtTokenProvider(
            @Value("${app.jwt.secret}") String jwtSecret,
            @Value("${app.jwt.expiration}") long jwtExpiration) {
        // 将字符串密钥转换为 SecretKey 对象
        this.key = Keys.hmacShaKeyFor(jwtSecret.getBytes(StandardCharsets.UTF_8));
        this.expirationMs = jwtExpiration;
    }

    /**
     * 根据认证信息生成 JWT Token
     *
     * @param authentication Spring Security 认证对象
     * @return JWT 字符串
     */
    public String generateToken(Authentication authentication) {
        // 获取当前认证用户的用户名
        String username = authentication.getName();
        Date now = new Date();
        Date expiryDate = new Date(now.getTime() + expirationMs);

        return Jwts.builder()
                .subject(username)           // 设置主题（用户名）
                .issuedAt(now)               // 设置签发时间
                .expiration(expiryDate)      // 设置过期时间
                .signWith(key)               // 使用密钥签名
                .compact();                  // 生成紧凑格式的 JWT 字符串
    }

    /**
     * 根据用户名直接生成 JWT Token（用于注册后自动登录）
     *
     * @param username 用户名
     * @return JWT 字符串
     */
    public String generateTokenFromUsername(String username) {
        Date now = new Date();
        Date expiryDate = new Date(now.getTime() + expirationMs);

        return Jwts.builder()
                .subject(username)
                .issuedAt(now)
                .expiration(expiryDate)
                .signWith(key)
                .compact();
    }

    /**
     * 从 JWT Token 中提取用户名
     *
     * @param token JWT 字符串
     * @return 用户名
     */
    public String getUsernameFromToken(String token) {
        Claims claims = Jwts.parser()
                .verifyWith(key)
                .build()
                .parseSignedClaims(token)
                .getPayload();

        return claims.getSubject();
    }

    /**
     * 验证 JWT Token 是否有效
     *
     * @param token JWT 字符串
     * @return true=有效, false=无效（过期、签名错误等）
     */
    public boolean validateToken(String token) {
        try {
            Jwts.parser().verifyWith(key).build().parseSignedClaims(token);
            return true;
        } catch (SecurityException ex) {
            logger.error("无效的JWT签名: {}", ex.getMessage());
        } catch (MalformedJwtException ex) {
            logger.error("JWT格式错误: {}", ex.getMessage());
        } catch (ExpiredJwtException ex) {
            logger.error("JWT已过期: {}", ex.getMessage());
        } catch (UnsupportedJwtException ex) {
            logger.error("不支持的JWT: {}", ex.getMessage());
        } catch (IllegalArgumentException ex) {
            logger.error("JWT claims为空: {}", ex.getMessage());
        }
        return false;
    }
}
