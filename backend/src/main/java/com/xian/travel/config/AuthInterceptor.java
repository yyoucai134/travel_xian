package com.xian.travel.config;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
public class AuthInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        // 获取请求路径
        String path = request.getRequestURI();
        
        // 不需要认证的路径
        if (path.startsWith("/api/auth") || 
            path.startsWith("/api/health") ||
            path.startsWith("/api/weather") ||
            path.startsWith("/api/itinerary/generate") ||
            path.startsWith("/api/itinerary/modify")) {
            return true;
        }
        
        // 获取Authorization头
        String authHeader = request.getHeader("Authorization");
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.getWriter().write("{\"code\": 401, \"message\": \"未授权访问\", \"data\": null}");
            return false;
        }
        
        // 提取token
        String token = authHeader.substring(7);
        
        // 简单验证token格式
        if (!token.startsWith("mock-token-")) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.getWriter().write("{\"code\": 401, \"message\": \"无效的token\", \"data\": null}");
            return false;
        }
        
        // 从token中提取用户ID
        try {
            String userIdStr = token.substring("mock-token-".length());
            Long userId = Long.parseLong(userIdStr);
            // 将用户ID设置到请求属性中
            request.setAttribute("userId", userId);
            // 这里可以添加更多的验证逻辑，比如检查用户是否存在
            return true;
        } catch (Exception e) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.getWriter().write("{\"code\": 401, \"message\": \"无效的token\", \"data\": null}");
            return false;
        }
    }
}
