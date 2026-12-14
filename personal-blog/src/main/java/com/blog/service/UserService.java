package com.blog.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.blog.dto.UserLoginDTO;
import com.blog.dto.UserRegisterDTO;
import com.blog.entity.User;
import com.blog.vo.UserVO;

/**
 * 用户服务接口
 */
public interface UserService extends IService<User> {
    
    /**
     * 用户注册
     * 
     * @param registerDTO 注册信息
     * @return 注册成功的用户信息
     */
    UserVO register(UserRegisterDTO registerDTO);
    
    /**
     * 用户登录
     * 
     * @param loginDTO 登录信息
     * @return 登录成功的用户信息（包含token）
     */
    UserVO login(UserLoginDTO loginDTO);
    
    /**
     * 根据用户名查询用户
     * 
     * @param username 用户名
     * @return 用户信息
     */
    User getByUsername(String username);
}
