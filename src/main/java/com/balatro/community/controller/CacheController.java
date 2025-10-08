package com.balatro.community.controller;

import com.balatro.community.annotation.LoginRequired;
import com.balatro.community.service.CacheService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * 缓存管理控制器（管理员功能）
 */
@RestController
@RequestMapping("/admin/cache")
@CrossOrigin(origins = "*")
public class CacheController {
    
    @Autowired
    private CacheService cacheService;
    
    /**
     * 清空所有缓存
     */
    @DeleteMapping("/clear")
    @LoginRequired(admin = true, description = "清空缓存需要管理员权限")
    public ResponseEntity<?> clearAllCache() {
        try {
            cacheService.deletePattern("*");
            
            Map<String, String> result = new HashMap<>();
            result.put("message", "所有缓存已清空");
            return ResponseEntity.ok(result);
            
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", "清空缓存失败: " + e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
    
    /**
     * 清空指定模式的缓存
     */
    @DeleteMapping("/clear/{pattern}")
    @LoginRequired(admin = true, description = "清空缓存需要管理员权限")
    public ResponseEntity<?> clearCacheByPattern(@PathVariable String pattern) {
        try {
            cacheService.deletePattern(pattern);
            
            Map<String, String> result = new HashMap<>();
            result.put("message", "缓存已清空: " + pattern);
            return ResponseEntity.ok(result);
            
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", "清空缓存失败: " + e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
    
    /**
     * 获取缓存信息
     */
    @GetMapping("/info")
    @LoginRequired(admin = true, description = "获取缓存信息需要管理员权限")
    public ResponseEntity<?> getCacheInfo() {
        try {
            Map<String, Object> info = new HashMap<>();
            
            // 这里可以添加更多缓存统计信息
            info.put("message", "缓存服务正常运行");
            info.put("timestamp", System.currentTimeMillis());
            
            return ResponseEntity.ok(info);
            
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", "获取缓存信息失败: " + e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
}


