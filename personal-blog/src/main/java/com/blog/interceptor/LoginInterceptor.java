package com.blog.interceptor;

import com.blog.utils.UserContext;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.servlet.HandlerInterceptor;

import java.util.regex.Pattern;

/**
 * 登录拦截器
 * 
 * 功能：检查用户是否已登录
 * 执行顺序：在 RefreshTokenInterceptor 之后执行
 * 
 * 注意：不在此拦截器中清除 UserContext，由 RefreshTokenInterceptor 统一处理
 */
public class LoginInterceptor implements HandlerInterceptor {

    // 文章详情路径正则：/articles/{数字ID}
    private static final Pattern ARTICLE_DETAIL_PATTERN = Pattern.compile("^/articles/\\d+$");

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        String uri = request.getRequestURI();
        // 去掉 context-path（/api）
        String contextPath = request.getContextPath();
        if (contextPath != null && !contextPath.isEmpty()) {
            uri = uri.substring(contextPath.length());
        }
        
        // 放行文章详情页（GET /articles/{id}）
        if ("GET".equalsIgnoreCase(request.getMethod()) && ARTICLE_DETAIL_PATTERN.matcher(uri).matches()) {
            return true;
        }
        
        // 判断是否拦截（ThreadLocal中是否有用户）
        if (UserContext.getCurrentUser() == null) {
            // 不存在则拦截，返回401未授权
            response.setStatus(401);
            response.setContentType("application/json;charset=UTF-8");
            response.getWriter().write("{\"code\":401,\"message\":\"请先登录\"}");
            return false;
        }
        // 已登录，放行
        return true;
    }
    

}
