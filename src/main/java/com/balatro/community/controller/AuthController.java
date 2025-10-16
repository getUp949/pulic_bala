package com.balatro.community.controller;

import com.balatro.community.dto.AuthResponse;
import com.balatro.community.dto.LoginRequest;
import com.balatro.community.dto.RegisterRequest;
import com.balatro.community.entity.User;
import com.balatro.community.util.JwtUtil;
import com.balatro.community.service.UserService;
import com.balatro.community.service.RedisService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * 认证控制器
 */
@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "*")
public class AuthController {
    
    @Autowired
    private UserService userService;
    
    @Autowired
    private JwtUtil jwtUtil;
    
    @Autowired
    private RedisService redisService;
    
    /**
     * 用户登录
     */
    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody LoginRequest loginRequest) {
        try {
            User user = userService.findByUsernameOrEmail(loginRequest.getUsernameOrEmail());
            if (user == null) {
                throw new RuntimeException("用户不存在");
            }
            
            // 验证密码
            if (!userService.checkPassword(loginRequest.getPassword(), user.getPasswordHash())) {
                throw new RuntimeException("密码错误");
            }
            
            // 生成JWT token
            String token = jwtUtil.generateToken(user.getId(), user.getUsername(), user.getRole());
            
            // 存储token到Redis
            redisService.storeToken(token, user.getId(), user.getUsername(), user.getRole());
            
            AuthResponse response = new AuthResponse(
                token, 
                user.getId(), 
                user.getUsername(), 
                user.getEmail()
            );
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
    
    /**
     * 用户注册
     */
    @PostMapping("/register")
    public ResponseEntity<?> register(@Valid @RequestBody RegisterRequest registerRequest) {
        try {
            User user = userService.registerUser(
                registerRequest.getUsername(),
                registerRequest.getEmail(),
                registerRequest.getPassword()
            );
            
            // 生成JWT token
            String token = jwtUtil.generateToken(user.getId(), user.getUsername(), user.getRole());
            
            // 存储token到Redis
            redisService.storeToken(token, user.getId(), user.getUsername(), user.getRole());
            
            AuthResponse response = new AuthResponse(
                token, 
                user.getId(), 
                user.getUsername(), 
                user.getEmail()
            );
            
            return ResponseEntity.ok(response);
            
        } catch (RuntimeException e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
    
    /**
     * 检查用户名是否可用
     */
    @GetMapping("/check-username/{username}")
    public ResponseEntity<?> checkUsername(@PathVariable String username) {
        boolean exists = userService.existsByUsername(username);
        Map<String, Object> response = new HashMap<>();
        response.put("available", !exists);
        response.put("message", exists ? "用户名已存在" : "用户名可用");
        return ResponseEntity.ok(response);
    }
    
    /**
     * 检查邮箱是否可用
     */
    @GetMapping("/check-email/{email}")
    public ResponseEntity<?> checkEmail(@PathVariable String email) {
        boolean exists = userService.existsByEmail(email);
        Map<String, Object> response = new HashMap<>();
        response.put("available", !exists);
        response.put("message", exists ? "邮箱已存在" : "邮箱可用");
        return ResponseEntity.ok(response);
    }
    
    /**
     * 用户登出
     */
    @PostMapping("/logout")
    public ResponseEntity<?> logout(@RequestHeader("Authorization") String authHeader) {
        try {
            String token = jwtUtil.extractTokenFromHeader(authHeader);
            if (token != null) {
                // 从Redis中删除token
                redisService.deleteToken(token);
            }
            
            Map<String, String> response = new HashMap<>();
            response.put("message", "登出成功");
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", "登出失败");
            return ResponseEntity.badRequest().body(error);
        }
    }
}


