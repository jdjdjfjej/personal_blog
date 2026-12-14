package com.blog.config;

import com.blog.interceptor.LoginInterceptor;
import com.blog.interceptor.RefreshTokenInterceptor;
import com.blog.utils.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Web MVC 配置类
 * 
 * 拦截器执行顺序：
 * 1. RefreshTokenInterceptor (order=0): 从 JWT 获取用户信息，存入 ThreadLocal
 * 2. LoginInterceptor (order=1): 检查 ThreadLocal 中是否有用户，没有则拦截
 * 
 * 前台公开接口（无需登录）：
 * - 认证相关：/auth/**
 * - 文章列表和详情：GET /articles, GET /articles/{id}
 * - 分类相关：/categories/list, /categories/list-with-count 等
 * - 评论查看：/comment/article/**, /comment/count/**
 * 
 * 后台管理接口（需要登录）：
 * - 文章管理：POST/PUT/DELETE /articles/**
 * - 分类管理：POST/PUT/DELETE /categories/**
 * - 文章审核：/articles/review/**
 * - 我的文章：/articles/my
 */
@Configuration
public class WebConfig implements WebMvcConfigurer {
    
    @Autowired
    private JwtUtil jwtUtil;

    /**
     * 注册拦截器
     */
    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        // 前台公开路径（无需登录）
        String[] publicPaths = {
                // 认证相关
                "/auth/**",
                // 错误页面
                "/error",
                "/favicon.ico",
                // 前台文章列表
                "/articles",
                // 分类查看
                "/categories/list",
                "/categories/list-with-count",
                "/categories/list-with-articles",
                "/categories/*/articles",
                // 评论查看
                "/comment/article/**",
                "/comment/count/**"
        };
        
        // 1. RefreshTokenInterceptor: 从 JWT 获取用户信息（所有请求都执行）
        // 即使是公开接口，也需要尝试获取用户信息（用于显示登录状态等）
        registry.addInterceptor(new RefreshTokenInterceptor(jwtUtil))
                .addPathPatterns("/**")
                .order(0);
        
        // 2. LoginInterceptor: 检查是否登录（只拦截需要登录的接口）
        registry.addInterceptor(new LoginInterceptor())
                .addPathPatterns("/**")
                .excludePathPatterns(publicPaths)
                .order(1);
    }
}
