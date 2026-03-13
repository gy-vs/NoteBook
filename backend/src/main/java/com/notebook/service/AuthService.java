package com.notebook.service;

import com.notebook.dto.LoginDTO;
import com.notebook.entity.User;
import com.notebook.mapper.UserMapper;
import com.notebook.util.JwtUtil;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Service
public class AuthService {
    
    private final UserMapper userMapper;
    private final JwtUtil jwtUtil;
    private static final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
    
    public AuthService(UserMapper userMapper, JwtUtil jwtUtil) {
        this.userMapper = userMapper;
        this.jwtUtil = jwtUtil;
    }
    
    public Map<String, Object> login(LoginDTO dto) {
        User user = userMapper.findByUsername(dto.getUsername());
        if (user == null) {
            throw new IllegalArgumentException("用户名或密码错误");
        }
        
        if (!passwordEncoder.matches(dto.getPassword(), user.getPassword())) {
            throw new IllegalArgumentException("用户名或密码错误");
        }
        
        String token = jwtUtil.generateToken(user.getId(), user.getUsername(), user.getNickname());
        
        Map<String, Object> result = new HashMap<>();
        result.put("token", token);
        result.put("user", Map.of(
            "id", user.getId(),
            "username", user.getUsername(),
            "nickname", user.getNickname()
        ));
        
        return result;
    }
    
    public User getUserFromToken(String token) {
        try {
            jwtUtil.validateToken(token);
            Long userId = jwtUtil.getUserId(token);
            return userMapper.selectById(userId);
        } catch (Exception e) {
            return null;
        }
    }
    
    public Map<String, Object> getUserInfoFromToken(String token) {
        jwtUtil.validateToken(token);
        return Map.of(
            "id", jwtUtil.getUserId(token),
            "username", jwtUtil.getUsername(token),
            "nickname", jwtUtil.getNickname(token)
        );
    }
    
    public static String encryptPassword(String password) {
        return passwordEncoder.encode(password);
    }
}
