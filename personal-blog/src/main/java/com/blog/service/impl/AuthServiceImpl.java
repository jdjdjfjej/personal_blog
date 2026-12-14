package com.blog.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;

import com.blog.dto.UserRegisterDTO;
import com.blog.entity.Role;
import com.blog.entity.User;
import com.blog.mapper.RoleMapper;
import com.blog.mapper.UserMapper;
import com.blog.mapper.UserRoleMapper;
import com.blog.service.AuthService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 认证服务实现类
 */
@Service
public class AuthServiceImpl implements AuthService {

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private RoleMapper roleMapper;

    @Autowired
    private UserRoleMapper userRoleMapper;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public void register(UserRegisterDTO request) {
        // 检查用户名是否已存在
        QueryWrapper<User> query = new QueryWrapper<>();
        query.eq("username", request.getUsername());
        if (userMapper.selectCount(query) > 0) {
            throw new RuntimeException("用户名已存在");
        }

        // 检查邮箱是否已存在
        query = new QueryWrapper<>();
        query.eq("email", request.getEmail());
        if (userMapper.selectCount(query) > 0) {
            throw new RuntimeException("邮箱已被注册");
        }

        // 创建用户
        User user = new User();
        user.setUsername(request.getUsername());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setEmail(request.getEmail());
        user.setNickname(request.getNickname() != null ? request.getNickname() : request.getUsername());
        user.setStatus(1);

        userMapper.insert(user);

        // 分配默认角色（普通用户）
        QueryWrapper<Role> roleQuery = new QueryWrapper<>();
        roleQuery.eq("role_code", "USER");
        Role userRole = roleMapper.selectOne(roleQuery);

        if (userRole != null) {
            // 插入用户角色关联
            userRoleMapper.insertUserRole(user.getId(), userRole.getId());
        }
    }
}
