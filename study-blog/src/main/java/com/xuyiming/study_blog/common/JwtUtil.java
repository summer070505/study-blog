package com.xuyiming.study_blog.common;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import java.util.Date;
import java.util.Map;
import javax.crypto.SecretKey;

public class JwtUtil {

    // 固定的密钥（确保重启后 Token 依然有效）
    private static final SecretKey KEY = Keys.hmacShaKeyFor("xuyiming_study_blog_app_secret_key_2024".getBytes());

    // 过期时间：24小时
    private static final long EXPIRATION = 1000 * 60 * 60 * 24;

    /**
     * 生成 JWT
     * @param claims 载荷，建议包含 userId, username 等
     */
    public static String generateToken(Map<String, Object> claims) {
        return Jwts.builder()
                .setClaims(claims)
                .setExpiration(new Date(System.currentTimeMillis() + EXPIRATION))
                .signWith(KEY)
                .compact();
    }

    /**
     * 解析 JWT，返回 Claims
     */
    public static Claims parseToken(String token) {
        try {
            return Jwts.parserBuilder()
                    .setSigningKey(KEY)
                    .build()
                    .parseClaimsJws(token)
                    .getBody();
        } catch (ExpiredJwtException e) {
            throw new RuntimeException("Token 已过期");
        } catch (MalformedJwtException e) {
            throw new RuntimeException("Token 格式错误");
        } catch (SignatureException e) {
            throw new RuntimeException("Token 签名无效");
        } catch (Exception e) {
            throw new RuntimeException("Token 无效：" + e.getMessage());
        }
    }

    /**
     * 从 Token 中获取用户 ID（便捷方法）
     * 前提：生成 Token 时 claims 中已存入 "userId" 键
     */
    public static Long getUserIdFromToken(String token) {
        Claims claims = parseToken(token);
        return claims.get("userId", Long.class);
    }

    /**
     * 从 Token 中获取用户名（便捷方法）
     * 前提：生成 Token 时 claims 中已存入 "username" 键
     */
    public static String getUsernameFromToken(String token) {
        Claims claims = parseToken(token);
        return claims.get("username", String.class);
    }

    // 获取 token 的剩余有效时间（毫秒）
    public static long getExpirationTime(String token) {
        Claims claims = parseToken(token);
        Date expiration = claims.getExpiration();
        long now = System.currentTimeMillis();
        return expiration.getTime() - now;
    }
}