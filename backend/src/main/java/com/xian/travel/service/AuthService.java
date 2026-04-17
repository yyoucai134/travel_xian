package com.xian.travel.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.xian.travel.domain.User;
import com.xian.travel.dto.LoginRequest;
import com.xian.travel.dto.RegisterRequest;
import com.xian.travel.dto.AuthResponse;
import com.xian.travel.mapper.UserMapper;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class AuthService {

    private final UserMapper userMapper;

    public AuthService(UserMapper userMapper) {
        this.userMapper = userMapper;
    }

    public AuthResponse register(RegisterRequest request) {
        // 检查用户名是否已存在
        QueryWrapper<User> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("username", request.username());
        if (userMapper.selectOne(queryWrapper) != null) {
            throw new RuntimeException("用户名已存在");
        }

        // 检查邮箱是否已存在
        queryWrapper.clear();
        queryWrapper.eq("email", request.email());
        if (userMapper.selectOne(queryWrapper) != null) {
            throw new RuntimeException("邮箱已存在");
        }

        // 创建新用户
        User user = new User();
        user.setUsername(request.username());
        user.setPassword(request.password()); // 实际项目中应该使用密码加密
        user.setEmail(request.email());
        user.setCreatedAt(LocalDateTime.now());
        userMapper.insert(user);

        // 生成token（实际项目中应该使用JWT）
        String token = "mock-token-" + user.getId();

        return new AuthResponse(token, user);
    }

    public AuthResponse login(LoginRequest request) {
        // 查找用户
        QueryWrapper<User> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("username", request.username())
                .eq("password", request.password());
        User user = userMapper.selectOne(queryWrapper);
        if (user == null) {
            throw new RuntimeException("用户名或密码错误");
        }

        // 生成token（实际项目中应该使用JWT）
        String token = "mock-token-" + user.getId();

        return new AuthResponse(token, user);
    }

    public void logout(String token) {
        // 实际项目中应该从token存储中移除token
        System.out.println("用户登出，token: " + token);
    }

    public User getUserByUsername(String username) {
        QueryWrapper<User> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("username", username);
        return userMapper.selectOne(queryWrapper);
    }
}
