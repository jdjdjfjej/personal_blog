package com.blog.service;


import com.blog.dto.UserRegisterDTO;

/**
 * 认证服务接口
 */
public interface AuthService {

    /**
     * 用户注册
     */
    void register(UserRegisterDTO request);
}
