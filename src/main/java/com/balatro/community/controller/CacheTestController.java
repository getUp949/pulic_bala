package com.balatro.community.controller;

import com.balatro.community.annotation.LoginRequired;
import com.balatro.community.service.CacheService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * 缓存测试控制器
 * 用于测试 @Cacheable 注解和缓存功能
 */
@RestController
@RequestMapping("/test/cache")
@CrossOrigin(origins = "*")
public class CacheTestController {
    
    @Autowired
    private CacheService cacheService;
    
    /**
     * 测试 @Cacheable 注解
     */
    @GetMapping("/cacheable/{id}")
    @Cacheable(value = "test_cache", key = "#id")
    public ResponseEntity<?> testCacheable(@PathVariable Long id) {
        Map<String, Object> result = new HashMap<>();
        result.put("id", id);
        result.put("message", "这是从数据库查询的数据");
        result.put("timestamp", LocalDateTime.now());
        result.put("cached", false);
        
        return ResponseEntity.ok(result);
    }
    
    /**
     * 测试手动缓存操作
     */
    @GetMapping("/manual/{key}")
    public ResponseEntity<?> testManualCache(@PathVariable String key) {
        // 尝试从缓存获取
        Object cached = cacheService.get("test:manual:" + key);
        
        if (cached != null) {
            Map<String, Object> result = new HashMap<>();
            result.put("key", key);
            result.put("data", cached);
            result.put("fromCache", true);
            result.put("timestamp", LocalDateTime.now());
            return ResponseEntity.ok(result);
        }
        
        // 模拟数据库查询
        Map<String, Object> data = new HashMap<>();
        data.put("id", key);
        data.put("name", "测试数据 " + key);
        data.put("createdAt", LocalDateTime.now());
        
        // 存储到缓存
        cacheService.set("test:manual:" + key, data, 300); // 5分钟过期
        
        Map<String, Object> result = new HashMap<>();
        result.put("key", key);
        result.put("data", data);
        result.put("fromCache", false);
        result.put("timestamp", LocalDateTime.now());
        
        return ResponseEntity.ok(result);
    }
    
    /**
     * 清除测试缓存
     */
    @DeleteMapping("/clear")
    @LoginRequired(admin = true, description = "清除测试缓存需要管理员权限")
    public ResponseEntity<?> clearTestCache() {
        try {
            // 清除 @Cacheable 缓存
            cacheService.deletePattern("test_cache:*");
            
            // 清除手动缓存
            cacheService.deletePattern("test:manual:*");
            
            Map<String, String> result = new HashMap<>();
            result.put("message", "测试缓存已清除");
            return ResponseEntity.ok(result);
            
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", "清除缓存失败: " + e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
    
    /**
     * 测试复杂对象缓存
     */
    @GetMapping("/complex/{id}")
    @Cacheable(value = "complex_cache", key = "#id")
    public ResponseEntity<?> testComplexObject(@PathVariable Long id) {
        ComplexObject obj = new ComplexObject();
        obj.setId(id);
        obj.setName("复杂对象 " + id);
        obj.setCreatedAt(LocalDateTime.now());
        obj.setActive(true);
        obj.setScore(95.5);
        
        Map<String, Object> result = new HashMap<>();
        result.put("object", obj);
        result.put("cached", false);
        result.put("timestamp", LocalDateTime.now());
        
        return ResponseEntity.ok(result);
    }
    
    /**
     * 复杂对象内部类
     */
    public static class ComplexObject {
        private Long id;
        private String name;
        private LocalDateTime createdAt;
        private Boolean active;
        private Double score;
        
        // 构造函数
        public ComplexObject() {}
        
        // Getter 和 Setter
        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }
        
        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
        
        public LocalDateTime getCreatedAt() { return createdAt; }
        public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
        
        public Boolean getActive() { return active; }
        public void setActive(Boolean active) { this.active = active; }
        
        public Double getScore() { return score; }
        public void setScore(Double score) { this.score = score; }
        
        @Override
        public String toString() {
            return "ComplexObject{" +
                    "id=" + id +
                    ", name='" + name + '\'' +
                    ", createdAt=" + createdAt +
                    ", active=" + active +
                    ", score=" + score +
                    '}';
        }
    }
}

