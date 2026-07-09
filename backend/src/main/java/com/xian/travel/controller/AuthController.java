package com.xian.travel.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.xian.travel.common.ApiResponse;
import com.xian.travel.domain.User;
import com.xian.travel.dto.LoginRequest;
import com.xian.travel.dto.RegisterRequest;
import com.xian.travel.mapper.UserMapper;
import com.xian.travel.service.AuthService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;
    private final UserMapper userMapper;

    public AuthController(AuthService authService, UserMapper userMapper) {
        this.authService = authService;
        this.userMapper = userMapper;
    }

    @PostMapping("/register")
    public ApiResponse<?> register(@RequestBody RegisterRequest request) {
        try {
            var response = authService.register(request);
            return ApiResponse.ok(response);
        } catch (Exception e) {
            return ApiResponse.fail(400, e.getMessage());
        }
    }

    @PostMapping("/login")
    public ApiResponse<?> login(@RequestBody LoginRequest request) {
        try {
            var response = authService.login(request);
            return ApiResponse.ok(response);
        } catch (Exception e) {
            return ApiResponse.fail(401, e.getMessage());
        }
    }

    @PostMapping("/logout")
    public ApiResponse<?> logout(@RequestHeader("Authorization") String token) {
        try {
            // 移除Bearer前缀
            if (token.startsWith("Bearer ")) {
                token = token.substring(7);
            }
            authService.logout(token);
            return ApiResponse.ok();
        } catch (Exception e) {
            return ApiResponse.fail(400, e.getMessage());
        }
    }

    @GetMapping("/userinfo")
    public ApiResponse<?> getUserInfo(@RequestHeader("Authorization") String token) {
        try {
            // 移除Bearer前缀
            if (token.startsWith("Bearer ")) {
                token = token.substring(7);
            }
            
            // 从token中提取用户ID
            String userIdStr = token.substring("mock-token-".length());
            Long userId = Long.parseLong(userIdStr);
            
            // 查找用户
            QueryWrapper<User> queryWrapper = new QueryWrapper<>();
            queryWrapper.eq("id", userId);
            User user = userMapper.selectOne(queryWrapper);
            
            if (user == null) {
                return ApiResponse.fail(404, "用户不存在");
            }
            
            return ApiResponse.ok(user);
        } catch (Exception e) {
            return ApiResponse.fail(400, e.getMessage());
        }
    }
}
