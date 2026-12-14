package com.blog.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.blog.dto.UserLoginDTO;
import com.blog.dto.UserRegisterDTO;
import com.blog.entity.Role;
import com.blog.entity.User;
import com.blog.mapper.PermissionMapper;
import com.blog.mapper.RoleMapper;
import com.blog.mapper.UserMapper;
import com.blog.service.UserService;
import com.blog.utils.JwtUtil;
import com.blog.vo.UserVO;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 用户服务实现类
 */
@Service
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements UserService {
    
    @Autowired
    private UserMapper userMapper;
    
    @Autowired
    private RoleMapper roleMapper;
    
    @Autowired
    private PermissionMapper permissionMapper;
    
    @Autowired
    private PasswordEncoder passwordEncoder;
    
    @Autowired
    private JwtUtil jwtUtil;
    
    /**
     * 用户注册
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public UserVO register(UserRegisterDTO registerDTO) {
        // 1. 检查用户名是否已存在
        LambdaQueryWrapper<User> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(User::getUsername, registerDTO.getUsername());
        User existingUser = userMapper.selectOne(queryWrapper);
        
        if (existingUser != null) {
            throw new RuntimeException("用户名已存在");
        }
        
        // 2. 检查邮箱是否已存在
        queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(User::getEmail, registerDTO.getEmail());
        existingUser = userMapper.selectOne(queryWrapper);
        
        if (existingUser != null) {
            throw new RuntimeException("邮箱已被注册");
        }
        
        // 3. 创建用户对象
        User user = new User();
        user.setUsername(registerDTO.getUsername());
        user.setPassword(passwordEncoder.encode(registerDTO.getPassword()));  // 加密密码
        user.setEmail(registerDTO.getEmail());
        user.setNickname(registerDTO.getNickname() != null ? registerDTO.getNickname() : registerDTO.getUsername());
        user.setStatus(1);  // 正常状态
        
        // 4. 保存用户
        userMapper.insert(user);
        
        // 5. 分配普通用户角色（角色ID=2）
        roleMapper.insertUserRole(user.getId(), 2L);
        
        // 6. 转换为 VO
        UserVO userVO = new UserVO();
        BeanUtils.copyProperties(user, userVO);
        userVO.setRoles(List.of("USER"));
        
        System.out.println("用户注册成功: " + user.getUsername());
        
        return userVO;
    }
    
    /**
     * 用户登录
     */
    @Override
    public UserVO login(UserLoginDTO loginDTO) {
        // 1. 根据用户名查询用户
        User user = getByUsername(loginDTO.getUsername());
        if (user == null) {
            throw new RuntimeException("用户名或密码错误");
        }
        
        // 2. 验证密码
        if (!passwordEncoder.matches(loginDTO.getPassword(), user.getPassword())) {
            throw new RuntimeException("用户名或密码错误");
        }
        
        // 3. 检查用户状态
        if (user.getStatus() == 0) {
            throw new RuntimeException("用户已被禁用");
        }
        
        // 4. 查询用户角色
        List<String> roles = roleMapper.selectRoleCodesByUserId(user.getId());
        
        // 5. 查询用户权限
        List<String> permissions = permissionMapper.selectPermissionCodesByUserId(user.getId());
        
        // 6. 设置用户角色对象（用于JWT生成）
        List<Role> roleList = roles.stream().map(roleCode -> {
            Role role = new Role();
            role.setRoleCode(roleCode);
            return role;
        }).collect(Collectors.toList());
        user.setRoles(roleList);
        
        // 7. 生成 JWT token
        String token = jwtUtil.generateToken(user, permissions);
        
        // 8. 转换为 VO
        UserVO userVO = new UserVO();
        BeanUtils.copyProperties(user, userVO);
        userVO.setRoles(roles);
        userVO.setPermissions(permissions);
        userVO.setToken(token);
        
        System.out.println("用户登录成功: " + user.getUsername() + ", 权限: " + permissions);
        
        return userVO;
    }
    
    /**
     * 根据用户名查询用户
     */
    @Override
    public User getByUsername(String username) {
        LambdaQueryWrapper<User> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(User::getUsername, username);
        return userMapper.selectOne(queryWrapper);
    }
}
