package com.notebook.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.notebook.common.Result;
import com.notebook.util.JwtUtil;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
public class AuthInterceptor implements HandlerInterceptor {
    
    private final JwtUtil jwtUtil;
    private final ObjectMapper objectMapper = new ObjectMapper();
    
    public AuthInterceptor(JwtUtil jwtUtil) {
        this.jwtUtil = jwtUtil;
    }
    
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }
        
        String token = request.getHeader("Authorization");
        if (token == null || !token.startsWith("Bearer ")) {
            sendUnauthorized(response, "请先登录");
            return false;
        }
        
        String realToken = token.substring(7);
        try {
            jwtUtil.validateToken(realToken);
            Long userId = jwtUtil.getUserId(realToken);
            String username = jwtUtil.getUsername(realToken);
            String nickname = jwtUtil.getNickname(realToken);
            
            request.setAttribute("userId", userId);
            request.setAttribute("username", username);
            request.setAttribute("nickname", nickname);
            return true;
        } catch (RuntimeException e) {
            sendUnauthorized(response, e.getMessage());
            return false;
        }
    }
    
    private void sendUnauthorized(HttpServletResponse response, String message) throws Exception {
        response.setStatus(200);
        response.setContentType("application/json;charset=UTF-8");
        Result<?> result = Result.error(401, message);
        response.getWriter().write(objectMapper.writeValueAsString(result));
    }
}
