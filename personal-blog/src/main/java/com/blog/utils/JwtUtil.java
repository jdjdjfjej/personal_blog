package com.blog.utils;

import com.blog.entity.Role;
import com.blog.entity.User;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.stream.Collectors;

/**
 * JWT工具类
 * 用于生成和解析JWT Token
 */
@Component
public class JwtUtil {

    @Value("${jwt.secret}")
    private String secret;

    @Value("${jwt.expiration}")
    private Long expiration;

    /**
     * 生成JWT Token
     */
    public String generateToken(User user, List<String> permissions) {
        Map<String, Object> claims = new HashMap<>();
        claims.put("id", user.getId());
        claims.put("username", user.getUsername());
        claims.put("email", user.getEmail());
        claims.put("nickname", user.getNickname());
        claims.put("avatar", user.getAvatar());
        claims.put("status", user.getStatus());
        
        // 角色列表
        if (user.getRoles() != null) {
            String roles = user.getRoles().stream()
                    .map(Role::getRoleCode)
                    .collect(Collectors.joining(","));
            claims.put("roles", roles);
        }
        
        // 权限列表
        if (permissions != null) {
            claims.put("permissions", String.join(",", permissions));
        }

        return Jwts.builder()
                .claims(claims)
                .subject(user.getUsername())
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + expiration))
                .signWith(getSigningKey())
                .compact();
    }

    /**
     * 解析JWT Token
     */
    public Claims parseToken(String token) {
        return Jwts.parser()
                .verifyWith(getSigningKey())
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    /**
     * 从Token中获取用户信息
     */
    public User getUserFromToken(String token) {
        Claims claims = parseToken(token);
        
        User user = new User();
        user.setId(claims.get("id", Long.class));
        user.setUsername(claims.get("username", String.class));
        user.setEmail(claims.get("email", String.class));
        user.setNickname(claims.get("nickname", String.class));
        user.setAvatar(claims.get("avatar", String.class));
        user.setStatus(claims.get("status", Integer.class));
        
        // 解析角色
        String rolesStr = claims.get("roles", String.class);
        if (rolesStr != null && !rolesStr.isEmpty()) {
            List<Role> roles = Arrays.stream(rolesStr.split(","))
                    .filter(s -> !s.isEmpty())
                    .map(roleCode -> {
                        Role role = new Role();
                        role.setRoleCode(roleCode);
                        return role;
                    })
                    .collect(Collectors.toList());
            user.setRoles(roles);
        }
        
        return user;
    }

    /**
     * 从Token中获取权限列表
     */
    public List<String> getPermissionsFromToken(String token) {
        Claims claims = parseToken(token);
        String permissionsStr = claims.get("permissions", String.class);
        if (permissionsStr != null && !permissionsStr.isEmpty()) {
            return Arrays.asList(permissionsStr.split(","));
        }
        return Collections.emptyList();
    }

    /**
     * 验证Token是否有效
     */
    public boolean validateToken(String token) {
        try {
            parseToken(token);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * 获取签名密钥
     */
    private SecretKey getSigningKey() {
        byte[] keyBytes = secret.getBytes(StandardCharsets.UTF_8);
        return Keys.hmacShaKeyFor(keyBytes);
    }
}
