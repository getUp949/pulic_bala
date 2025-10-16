package com.balatro.community.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.concurrent.TimeUnit;

/**
 * Redis服务类
 */
@Service
public class RedisService {
    
    @Autowired
    private RedisTemplate<String, Object> redisTemplate;
    
    private static final String TOKEN_PREFIX = "token:";
    private static final String USER_PREFIX = "user:";
    private static final long DEFAULT_EXPIRE_TIME = 24 * 60 * 60; // 24小时，单位：秒
    
    /**
     * 存储token到Redis
     */
    public void storeToken(String token, Long userId, String username, String role) {
        String tokenKey = TOKEN_PREFIX + token;
        String userKey = USER_PREFIX + userId;
        
        // 存储token信息
        redisTemplate.opsForValue().set(tokenKey, userId, DEFAULT_EXPIRE_TIME, TimeUnit.SECONDS);
        
        // 存储用户信息
        UserInfo userInfo = new UserInfo(userId, username, role);
        redisTemplate.opsForValue().set(userKey, userInfo, DEFAULT_EXPIRE_TIME, TimeUnit.SECONDS);
    }
    
    /**
     * 从Redis获取用户ID
     */
    public Long getUserIdByToken(String token) {
        String tokenKey = TOKEN_PREFIX + token;
        Object userId = redisTemplate.opsForValue().get(tokenKey);
        if (userId == null) {
            return null;
        }
        
        // 处理不同的数字类型转换
        if (userId instanceof Long) {
            return (Long) userId;
        } else if (userId instanceof Integer) {
            return ((Integer) userId).longValue();
        } else if (userId instanceof Number) {
            return ((Number) userId).longValue();
        } else if (userId instanceof String) {
            // 处理字符串类型
            try {
                return Long.parseLong((String) userId);
            } catch (NumberFormatException e) {
                return null;
            }
        } else {
            // 尝试字符串转换
            try {
                return Long.parseLong(userId.toString());
            } catch (NumberFormatException e) {
                return null;
            }
        }
    }
    
    /**
     * 从Redis获取用户信息
     */
    public UserInfo getUserInfo(Long userId) {
        String userKey = USER_PREFIX + userId;
        Object userInfo = redisTemplate.opsForValue().get(userKey);
        if (userInfo == null) {
            return null;
        }
        
        // 处理不同的类型转换
        if (userInfo instanceof UserInfo) {
            return (UserInfo) userInfo;
        } else if (userInfo instanceof Map) {
            // 如果是Map类型，转换为UserInfo对象
            Map<?, ?> map = (Map<?, ?>) userInfo;
            UserInfo info = new UserInfo();
            info.setUserId(map.get("userId") != null ? Long.valueOf(map.get("userId").toString()) : null);
            info.setUsername(map.get("username") != null ? map.get("username").toString() : null);
            info.setRole(map.get("role") != null ? map.get("role").toString() : null);
            return info;
        } else {
            return null;
        }
    }
    
    /**
     * 验证token是否存在
     */
    public boolean isTokenValid(String token) {
        String tokenKey = TOKEN_PREFIX + token;
        return Boolean.TRUE.equals(redisTemplate.hasKey(tokenKey));
    }
    
    /**
     * 删除token
     */
    public void deleteToken(String token) {
        String tokenKey = TOKEN_PREFIX + token;
        redisTemplate.delete(tokenKey);
    }
    
    /**
     * 删除用户信息
     */
    public void deleteUserInfo(Long userId) {
        String userKey = USER_PREFIX + userId;
        redisTemplate.delete(userKey);
    }
    
    /**
     * 刷新token过期时间
     */
    public void refreshToken(String token) {
        String tokenKey = TOKEN_PREFIX + token;
        if (Boolean.TRUE.equals(redisTemplate.hasKey(tokenKey))) {
            redisTemplate.expire(tokenKey, DEFAULT_EXPIRE_TIME, TimeUnit.SECONDS);
        }
    }
    
    /**
     * 用户信息内部类
     */
    public static class UserInfo {
        private Long userId;
        private String username;
        private String role;
        
        public UserInfo() {}
        
        public UserInfo(Long userId, String username, String role) {
            this.userId = userId;
            this.username = username;
            this.role = role;
        }
        
        // Getters and Setters
        public Long getUserId() {
            return userId;
        }
        
        public void setUserId(Long userId) {
            this.userId = userId;
        }
        
        public String getUsername() {
            return username;
        }
        
        public void setUsername(String username) {
            this.username = username;
        }
        
        public String getRole() {
            return role;
        }
        
        public void setRole(String role) {
            this.role = role;
        }
    }
}
