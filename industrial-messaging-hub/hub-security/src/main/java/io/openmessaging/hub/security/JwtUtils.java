package io.openmessaging.hub.security;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.security.Key;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

/**
 * JWT工具类
 * 用于生成和解析JWT令牌
 */
@Component
public class JwtUtils {
    
    private static final Logger logger = LoggerFactory.getLogger(JwtUtils.class);
    
    // JWT密钥（实际应用中应从配置文件读取）
    private static final String JWT_SECRET = "industrial-messaging-hub-jwt-secret-key-2024";
    
    // JWT过期时间（1小时）
    private static final long JWT_EXPIRATION_MS = 3600000;
    
    // 生成JWT密钥
    private Key getSigningKey() {
        byte[] keyBytes = JWT_SECRET.getBytes();
        return Keys.hmacShaKeyFor(keyBytes);
    }
    
    /**
     * 生成JWT令牌
     * @param userId 用户ID
     * @param username 用户名
     * @param departmentId 部门ID
     * @param departmentName 部门名称
     * @return JWT令牌
     */
    public String generateJwtToken(String userId, String username, String departmentId, String departmentName) {
        logger.debug("Generating JWT token for user: {}", username);
        
        // 设置JWT声明
        Map<String, Object> claims = new HashMap<>();
        claims.put("userId", userId);
        claims.put("username", username);
        claims.put("departmentId", departmentId);
        claims.put("departmentName", departmentName);
        
        // 生成JWT令牌
        String token = Jwts.builder()
                .setClaims(claims)
                .setSubject(username)
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + JWT_EXPIRATION_MS))
                .signWith(getSigningKey(), SignatureAlgorithm.HS512)
                .compact();
        
        logger.debug("JWT token generated successfully for user: {}", username);
        return token;
    }
    
    /**
     * 解析JWT令牌
     * @param token JWT令牌
     * @return JWT声明
     */
    public Claims parseJwtToken(String token) {
        logger.debug("Parsing JWT token");
        
        try {
            Claims claims = Jwts.parserBuilder()
                    .setSigningKey(getSigningKey())
                    .build()
                    .parseClaimsJws(token)
                    .getBody();
            
            logger.debug("JWT token parsed successfully");
            return claims;
        } catch (ExpiredJwtException e) {
            logger.error("JWT token expired: {}", e.getMessage());
            throw new RuntimeException("JWT token expired", e);
        } catch (MalformedJwtException e) {
            logger.error("Invalid JWT token: {}", e.getMessage());
            throw new RuntimeException("Invalid JWT token", e);
        } catch (SignatureException e) {
            logger.error("Invalid JWT signature: {}", e.getMessage());
            throw new RuntimeException("Invalid JWT signature", e);
        } catch (IllegalArgumentException e) {
            logger.error("JWT claims string is empty: {}", e.getMessage());
            throw new RuntimeException("JWT claims string is empty", e);
        }
    }
    
    /**
     * 从JWT令牌中获取用户名
     * @param token JWT令牌
     * @return 用户名
     */
    public String getUsernameFromJwtToken(String token) {
        Claims claims = parseJwtToken(token);
        return claims.getSubject();
    }
    
    /**
     * 从JWT令牌中获取用户ID
     * @param token JWT令牌
     * @return 用户ID
     */
    public String getUserIdFromJwtToken(String token) {
        Claims claims = parseJwtToken(token);
        return claims.get("userId", String.class);
    }
    
    /**
     * 从JWT令牌中获取部门ID
     * @param token JWT令牌
     * @return 部门ID
     */
    public String getDepartmentIdFromJwtToken(String token) {
        Claims claims = parseJwtToken(token);
        return claims.get("departmentId", String.class);
    }
    
    /**
     * 从JWT令牌中获取部门名称
     * @param token JWT令牌
     * @return 部门名称
     */
    public String getDepartmentNameFromJwtToken(String token) {
        Claims claims = parseJwtToken(token);
        return claims.get("departmentName", String.class);
    }
    
    /**
     * 验证JWT令牌
     * @param token JWT令牌
     * @return 是否有效
     */
    public boolean validateJwtToken(String token) {
        try {
            parseJwtToken(token);
            return true;
        } catch (Exception e) {
            logger.error("Invalid JWT token: {}", e.getMessage());
            return false;
        }
    }
}