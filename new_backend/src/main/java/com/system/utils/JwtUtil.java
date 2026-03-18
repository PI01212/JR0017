package com.system.utils;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

/**
 * JWT工具类（适用于JJWT 0.11.5版本）
 */
@Slf4j
@Component
public class JwtUtil {

    @Value("${jwt.secret:default-secret-key-at-least-32-characters-long}")
    private String jwtSecret;

    @Value("${jwt.expiration:86400000}")
    private Long jwtExpiration;

    /**
     * 生成安全的HMAC SHA-256密钥
     */
    private SecretKey getSecretKey() {
        try {
            // 确保密钥长度足够（至少32个字符）
            String secret = jwtSecret;
            if (secret.length() < 32) {
                // 扩展密钥到32个字符
                StringBuilder sb = new StringBuilder(secret);
                while (sb.length() < 32) {
                    sb.append(secret);
                }
                secret = sb.substring(0, 32);
                log.warn("JWT密钥长度不足32位，已自动扩展。生产环境请使用至少32位的长密钥");
            }

            // 使用HMAC SHA-256算法的密钥生成方式
            // 注意：这里应该使用HMAC SHA-256的密钥，而不是AES密钥
            byte[] keyBytes = secret.getBytes(StandardCharsets.UTF_8);

            // 确保密钥长度为256位（32字节）的HMAC SHA-256密钥
            if (keyBytes.length < 32) {
                byte[] paddedKey = new byte[32];
                System.arraycopy(keyBytes, 0, paddedKey, 0, Math.min(keyBytes.length, 32));
                keyBytes = paddedKey;
            } else if (keyBytes.length > 32) {
                byte[] trimmedKey = new byte[32];
                System.arraycopy(keyBytes, 0, trimmedKey, 0, 32);
                keyBytes = trimmedKey;
            }

            return Keys.hmacShaKeyFor(keyBytes);
        } catch (Exception e) {
            log.error("生成JWT密钥失败", e);
            throw new RuntimeException("生成JWT密钥失败", e);
        }
    }

    /**
     * 生成JWT Token
     */
    public String createToken(String subject) {
        return createToken(subject, new HashMap<>());
    }

    /**
     * 生成JWT Token（带额外声明）
     */
    public String createToken(String subject, Map<String, Object> claims) {
        return createToken(subject, claims, jwtExpiration);
    }

    /**
     * 生成JWT Token（完整参数）
     */
    public String createToken(String subject, Map<String, Object> claims, Long ttlMillis) {
        try {
            if (ttlMillis == null) {
                ttlMillis = jwtExpiration;
            }

            Date now = new Date();
            Date expiration = new Date(now.getTime() + ttlMillis);

            // 使用JJWT 0.11.5 API
            var builder = Jwts.builder()
                    .setSubject(subject)
                    .setIssuedAt(now)
                    .setExpiration(expiration)
                    .signWith(getSecretKey(), SignatureAlgorithm.HS256);

            // 添加自定义声明
            if (claims != null && !claims.isEmpty()) {
                for (Map.Entry<String, Object> entry : claims.entrySet()) {
                    builder.claim(entry.getKey(), entry.getValue());
                }
            }

            return builder.compact();
        } catch (Exception e) {
            log.error("创建JWT Token失败", e);
            throw new RuntimeException("创建JWT Token失败", e);
        }
    }

    /**
     * 解析JWT Token
     */
    public Claims parseToken(String token) {
        try {
            if (token == null || token.trim().isEmpty()) {
                throw new RuntimeException("Token不能为空");
            }

            // 移除Bearer前缀
            if (token.startsWith("Bearer ")) {
                token = token.substring(7);
            }

            // 使用JJWT 0.11.5的解析方法
            return Jwts.parserBuilder()
                    .setSigningKey(getSecretKey())
                    .build()
                    .parseClaimsJws(token)
                    .getBody();
        } catch (io.jsonwebtoken.ExpiredJwtException e) {
            log.error("JWT Token已过期: {}", token);
            throw new RuntimeException("Token已过期", e);
        } catch (io.jsonwebtoken.UnsupportedJwtException e) {
            log.error("不支持的JWT Token格式: {}", token);
            throw new RuntimeException("不支持的Token格式", e);
        } catch (io.jsonwebtoken.MalformedJwtException e) {
            log.error("JWT Token格式错误: {}", token);
            throw new RuntimeException("Token格式错误", e);
        } catch (io.jsonwebtoken.security.SignatureException e) {
            log.error("JWT Token签名验证失败: {}", token);
            throw new RuntimeException("Token签名验证失败", e);
        } catch (IllegalArgumentException e) {
            log.error("JWT Token参数错误: {}", token);
            throw new RuntimeException("Token参数错误", e);
        } catch (Exception e) {
            log.error("解析JWT Token失败: {}", token, e);
            throw new RuntimeException("解析Token失败", e);
        }
    }

    /**
     * 验证JWT Token是否有效
     */
    public boolean validateToken(String token) {
        try {
            Claims claims = parseToken(token);
            return !isTokenExpired(claims);
        } catch (Exception e) {
            log.debug("JWT Token验证失败: {}", e.getMessage());
            return false;
        }
    }

    /**
     * 判断Token是否过期
     */
    private boolean isTokenExpired(Claims claims) {
        if (claims == null) {
            return true;
        }
        Date expiration = claims.getExpiration();
        return expiration == null || expiration.before(new Date());
    }

    /**
     * 从Token中获取用户ID
     */
    public String getUserIdFromToken(String token) {
        try {
            Claims claims = parseToken(token);
            return claims.getSubject();
        } catch (Exception e) {
            log.error("从Token中获取用户ID失败", e);
            return null;
        }
    }

    /**
     * 获取Token中的角色信息
     */
    public String getRoleFromToken(String token) {
        try {
            Claims claims = parseToken(token);
            return (String) claims.get("role");
        } catch (Exception e) {
            log.error("从Token中获取角色失败", e);
            return null;
        }
    }

    /**
     * 创建管理员Token
     */
    public String createAdminToken(String userId) {
        Map<String, Object> claims = new HashMap<>();
        claims.put("role", "ADMIN");
        claims.put("permissions", "all");
        return createToken(userId, claims);
    }

    /**
     * 创建用户Token
     */
    public String createUserToken(String userId) {
        Map<String, Object> claims = new HashMap<>();
        claims.put("role", "USER");
        return createToken(userId, claims);
    }

    /**
     * 获取Token过期时间
     */
    public Date getExpiration(String token) {
        try {
            Claims claims = parseToken(token);
            return claims.getExpiration();
        } catch (Exception e) {
            log.error("获取Token过期时间失败", e);
            return null;
        }
    }

    /**
     * 获取Token签发时间
     */
    public Date getIssuedAt(String token) {
        try {
            Claims claims = parseToken(token);
            return claims.getIssuedAt();
        } catch (Exception e) {
            log.error("获取Token签发时间失败", e);
            return null;
        }
    }

    /**
     * 获取剩余有效时间（毫秒）
     */
    public Long getRemainingMillis(String token) {
        try {
            Date expiration = getExpiration(token);
            if (expiration == null) {
                return 0L;
            }
            Date now = new Date();
            long remaining = expiration.getTime() - now.getTime();
            return Math.max(remaining, 0);
        } catch (Exception e) {
            log.error("获取Token剩余有效时间失败", e);
            return 0L;
        }
    }

    /**
     * 刷新Token
     */
    public String refreshToken(String token) {
        try {
            Claims claims = parseToken(token);
            String subject = claims.getSubject();

            // 创建新的声明，排除标准声明
            Map<String, Object> newClaims = new HashMap<>();
            claims.forEach((key, value) -> {
                if (!key.equals("iat") && !key.equals("exp") &&
                        !key.equals("iss") && !key.equals("aud") &&
                        !key.equals("jti") && !key.equals("sub")) {
                    newClaims.put(key, value);
                }
            });

            return createToken(subject, newClaims);
        } catch (Exception e) {
            log.error("刷新Token失败", e);
            throw new RuntimeException("刷新Token失败", e);
        }
    }
}