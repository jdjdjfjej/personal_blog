package com.blog.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

/**
 * Spring Security 配置类
 * 
 * 认证授权方式说明：
 * - 认证：使用 Redis + 拦截器（RefreshTokenInterceptor + LoginInterceptor）
 * - 授权：使用 Spring Security 的 @PreAuthorize 注解
 * 
 * 流程：
 * 1. RefreshTokenInterceptor 从 Redis 获取用户信息和权限
 * 2. 将权限设置到 SecurityContextHolder
 * 3. @PreAuthorize 注解检查权限
 * 
 * @author blog-system
 */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity  // 启用方法级权限控制（@PreAuthorize 等注解）
public class MySecurityConfig {

    /**
     * 密码加密器
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    /**
     * 配置 Spring Security 过滤器链
     * 
     * 由于认证由拦截器处理，这里放行所有请求
     */
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity security) throws Exception {
        security
                // 放行所有请求（认证由拦截器处理）
                .authorizeHttpRequests(authorize -> authorize
                        .anyRequest().permitAll()
                )
                // 禁用 CSRF（前后端分离项目）
                .csrf(csrf -> csrf.disable())
                // 禁用表单登录
                .formLogin(form -> form.disable())
                // 禁用 HTTP Basic 认证
                .httpBasic(basic -> basic.disable())
                // 配置会话管理为无状态
                .sessionManagement(session -> 
                        session.sessionCreationPolicy(org.springframework.security.config.http.SessionCreationPolicy.STATELESS)
                );
        
        return security.build();
    }
}
