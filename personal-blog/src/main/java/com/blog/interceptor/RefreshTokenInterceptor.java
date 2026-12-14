package com.blog.interceptor;

import cn.hutool.core.util.StrUtil;
import com.blog.entity.User;
import com.blog.utils.JwtUtil;
import com.blog.utils.UserContext;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.servlet.HandlerInterceptor;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Token刷新拦截器
 * 使用JWT进行用户认证
 */
public class RefreshTokenInterceptor implements HandlerInterceptor {

    private final JwtUtil jwtUtil;

    public RefreshTokenInterceptor(JwtUtil jwtUtil) {
        this.jwtUtil = jwtUtil;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        // 1. 获取请求头中的 token（支持 Bearer 前缀）
        String token = request.getHeader("Authorization");
        if (StrUtil.isBlank(token)) {
            token = request.getHeader("authorization");
        }
        
        if (StrUtil.isBlank(token)) {
            // 没有 token，不拦截，交给 LoginInterceptor 处理
            return true;
        }
        
        // 去除 Bearer 前缀
        if (token.startsWith("Bearer ")) {
            token = token.substring(7);
        }
        
        // 2. 验证并解析JWT Token
        if (!jwtUtil.validateToken(token)) {
            // Token无效，不拦截，交给 LoginInterceptor 处理
            return true;
        }
        
        try {
            // 3. 从JWT中获取用户信息
            User user = jwtUtil.getUserFromToken(token);
            
            // 4. 存入 ThreadLocal
            UserContext.setCurrentUser(user);
            
            // 5. 获取权限列表并设置到 Spring Security 上下文
            List<String> permissions = jwtUtil.getPermissionsFromToken(token);
            List<SimpleGrantedAuthority> authorities = Collections.emptyList();
            if (permissions != null && !permissions.isEmpty()) {
                authorities = permissions.stream()
                        .filter(StrUtil::isNotBlank)
                        .map(SimpleGrantedAuthority::new)
                        .collect(Collectors.toList());
            }
            
            // 6. 创建认证对象并设置到 SecurityContextHolder
            UsernamePasswordAuthenticationToken authentication = 
                    new UsernamePasswordAuthenticationToken(user, null, authorities);
            SecurityContextHolder.getContext().setAuthentication(authentication);
            
            System.out.println("用户信息已从JWT加载: " + user.getUsername() + ", 权限数: " + authorities.size());
            
        } catch (Exception e) {
            System.err.println("JWT解析失败: " + e.getMessage());
            // 解析失败，不拦截，交给 LoginInterceptor 处理
        }
        
        return true;
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) throws Exception {
        // 请求结束后清除 ThreadLocal 和 SecurityContext，防止内存泄漏
        UserContext.clear();
        SecurityContextHolder.clearContext();
    }
}
