package com.blog.config;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

public class MyPasswordEncoder implements PasswordEncoder {
    /**
     * 密码加密方法
     * @param rawPassword 密码明文，用户登录时输入的密码
     * @return 加密后的密码
     */
    @Override
    public String encode(CharSequence rawPassword) {
        // 这里使用BCryptPasswordEncoder对密码进行加密
        System.out.println("自定义密码解析器-encode方法执行");
        return new BCryptPasswordEncoder().encode(rawPassword);
    }
    /**
     * 密码校验方法
     * @param rawPassword 密码明文
     * @param encodedPassword 加密后的密码
     * @return 是否校验通过
     */
    @Override
    public boolean matches(CharSequence rawPassword, String encodedPassword) {
        System.out.println("自定义密码解析器-matches方法执行");
        return new BCryptPasswordEncoder().matches(rawPassword, encodedPassword);
    }
}
