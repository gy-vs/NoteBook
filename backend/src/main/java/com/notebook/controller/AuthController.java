package com.notebook.controller;

import com.notebook.common.Result;
import com.notebook.dto.LoginDTO;
import com.notebook.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    
    private final AuthService authService;
    
    public AuthController(AuthService authService) {
        this.authService = authService;
    }
    
    @PostMapping("/login")
    public Result<Map<String, Object>> login(@Valid @RequestBody LoginDTO dto) {
        try {
            Map<String, Object> result = authService.login(dto);
            return Result.success("登录成功", result);
        } catch (IllegalArgumentException e) {
            return Result.error(401, e.getMessage());
        }
    }
    
    @PostMapping("/logout")
    public Result<Void> logout() {
        return Result.success("退出成功", null);
    }
    
    @GetMapping("/me")
    public Result<Map<String, Object>> me(@RequestHeader(value = "Authorization", required = false) String token) {
        if (token == null || !token.startsWith("Bearer ")) {
            return Result.error(401, "未登录");
        }
        
        try {
            Map<String, Object> userInfo = authService.getUserInfoFromToken(token.substring(7));
            return Result.success(userInfo);
        } catch (RuntimeException e) {
            return Result.error(401, e.getMessage());
        }
    }
}
