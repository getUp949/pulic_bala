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
@RequestMapping("/api/admin/cache")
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
            // 获取详细的缓存统计信息
            Map<String, Object> cacheStats = cacheService.getCacheStats();
            
            // 添加成功标识
            cacheStats.put("success", true);
            cacheStats.put("message", "缓存统计信息获取成功");
            
            return ResponseEntity.ok(cacheStats);
            
        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("error", "获取缓存信息失败: " + e.getMessage());
            error.put("timestamp", System.currentTimeMillis());
            return ResponseEntity.badRequest().body(error);
        }
    }
}


