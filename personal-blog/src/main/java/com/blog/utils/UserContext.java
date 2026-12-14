package com.blog.utils;

import com.blog.entity.User;

/**
 * 用户上下文工具类
 * 使用 ThreadLocal 存储当前登录用户信息
 * 
 * 使用场景：
 * 1. 在 Service 层获取当前登录用户
 * 2. 在业务逻辑中判断用户权限
 * 3. 记录操作日志时获取操作人信息
 * 
 * @author blog-system
 */
public class UserContext {
    
    /**
     * ThreadLocal 存储当前用户
     * 每个线程独立存储，线程安全
     */
    private static final ThreadLocal<User> USER_THREAD_LOCAL = new ThreadLocal<>();
    
    /**
     * 设置当前登录用户到 ThreadLocal
     * @param user 当前登录用户对象
     */
    public static void setCurrentUser(User user) {
        USER_THREAD_LOCAL.set(user);
    }
    
    /**
     * 获取当前登录用户
     * @return 当前登录用户对象，如果未登录则返回 null
     */
    public static User getCurrentUser() {
        return USER_THREAD_LOCAL.get();
    }
    
    /**
     * 获取当前登录用户ID
     * 
     * @return 当前登录用户ID，如果未登录则返回 null
     */
    public static Long getCurrentUserId() {
        User user = USER_THREAD_LOCAL.get();
        return user != null ? user.getId() : null;
    }
    
    /**
     * 获取当前登录用户名
     * 
     * @return 当前登录用户名，如果未登录则返回 null
     */
    public static String getCurrentUsername() {
        User user = USER_THREAD_LOCAL.get();
        return user != null ? user.getUsername() : null;
    }
    
    /**
     * 判断当前是否有用户登录
     * @return true-已登录，false-未登录
     */
    public static boolean isLogin() {
        return USER_THREAD_LOCAL.get() != null;
    }
    
    /**
     * 清除当前线程的用户信息
     * 
     * 重要：必须在请求结束时调用，防止内存泄漏
     * 通常在拦截器或过滤器的 finally 块中调用
     */
    public static void clear() {
        USER_THREAD_LOCAL.remove();
    }
}
