package com.blog.config;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.blog.entity.User;
import com.blog.mapper.PermissionMapper;
import com.blog.mapper.RoleMapper;
import com.blog.mapper.UserMapper;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import java.util.List;

/**
 * 自定义用户详情服务
 * 用于 Spring Security 认证时加载用户信息和权限
 */
public class MyUserDetailsService implements UserDetailsService {
    private final UserMapper userMapper;
    private final PermissionMapper permissionMapper;
    private final RoleMapper roleMapper;

    public MyUserDetailsService(UserMapper userMapper, PermissionMapper permissionMapper, RoleMapper roleMapper) {
        this.userMapper = userMapper;
        this.permissionMapper = permissionMapper;
        this.roleMapper = roleMapper;
    }
    
    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        System.out.println("自定义登陆服务-loadUserByUsername方法执行，用户名: " + username);
        
        // 根据用户名查询用户
        LambdaQueryWrapper<User> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(User::getUsername, username);
        User user = userMapper.selectOne(queryWrapper);
        
        if (user == null) {
            System.err.println("用户不存在: " + username);
            throw new UsernameNotFoundException("该用户在系统中不存在");
        }
        
        // 检查用户状态
        if (user.getStatus() == 0) {
            throw new UsernameNotFoundException("该用户已被禁用");
        }
        
        System.out.println("找到用户: " + user.getUsername() + ", ID: " + user.getId());

        // 查询用户权限（根据用户ID）
        List<String> authorities = permissionMapper.selectListByUid(user.getId());
        System.out.println("用户权限：" + authorities);

        // 查询用户角色（根据用户ID）
        List<String> roles = roleMapper.selectListByUid(user.getId());
        System.out.println("用户角色：" + roles);
        
        // 为角色添加 ROLE_ 前缀
        for (String role : roles) {
            authorities.add("ROLE_" + role);
        }
        
        System.out.println("用户 " + user.getUsername() + " 的所有权限和角色：" + authorities);
        
        // 创建 UserDetails 对象
        UserDetails userDetails = new org.springframework.security.core.userdetails.User(
                user.getUsername(),
                user.getPassword(),
                AuthorityUtils.createAuthorityList(String.valueOf(authorities)) // 授予用户权限和角色
        );
        
        return userDetails;
    }
}