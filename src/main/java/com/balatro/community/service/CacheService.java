package com.balatro.community.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;

/**
 * 缓存服务类
 */
@Service
public class CacheService {
    
    @Autowired
    private RedisTemplate<String, Object> redisTemplate;
    
    // 默认过期时间（秒）
    private static final long DEFAULT_EXPIRE_TIME = 3600; // 1小时
    
    /**
     * 设置缓存
     */
    public void set(String key, Object value) {
        set(key, value, DEFAULT_EXPIRE_TIME);
    }
    
    /**
     * 设置缓存（带过期时间）
     */
    public void set(String key, Object value, long expireTime) {
        redisTemplate.opsForValue().set(key, value, expireTime, TimeUnit.SECONDS);
    }
    
    /**
     * 获取缓存
     */
    public Object get(String key) {
        return redisTemplate.opsForValue().get(key);
    }
    
    /**
     * 获取缓存（指定类型）
     */
    @SuppressWarnings("unchecked")
    public <T> T get(String key, Class<T> clazz) {
        Object value = get(key);
        if (value != null && clazz.isInstance(value)) {
            return (T) value;
        }
        return null;
    }
    
    /**
     * 删除缓存
     */
    public void delete(String key) {
        redisTemplate.delete(key);
    }
    
    /**
     * 批量删除缓存
     */
    public void deletePattern(String pattern) {
        redisTemplate.delete(redisTemplate.keys(pattern));
    }
    
    /**
     * 检查缓存是否存在
     */
    public boolean exists(String key) {
        return Boolean.TRUE.equals(redisTemplate.hasKey(key));
    }
    
    /**
     * 设置过期时间
     */
    public void expire(String key, long expireTime) {
        redisTemplate.expire(key, expireTime, TimeUnit.SECONDS);
    }
    
    /**
     * 获取过期时间
     */
    public long getExpire(String key) {
        Long expire = redisTemplate.getExpire(key, TimeUnit.SECONDS);
        return expire != null ? expire : -1;
    }
    
    /**
     * 递增
     */
    public long increment(String key) {
        Long result = redisTemplate.opsForValue().increment(key);
        return result != null ? result : 0;
    }
    
    /**
     * 递减
     */
    public long decrement(String key) {
        Long result = redisTemplate.opsForValue().decrement(key);
        return result != null ? result : 0;
    }
    
    /**
     * 设置Hash缓存
     */
    public void hSet(String key, String field, Object value) {
        redisTemplate.opsForHash().put(key, field, value);
    }
    
    /**
     * 获取Hash缓存
     */
    public Object hGet(String key, String field) {
        return redisTemplate.opsForHash().get(key, field);
    }
    
    /**
     * 删除Hash缓存
     */
    public void hDelete(String key, String field) {
        redisTemplate.opsForHash().delete(key, field);
    }
    
    /**
     * 检查Hash缓存是否存在
     */
    public boolean hExists(String key, String field) {
        return Boolean.TRUE.equals(redisTemplate.opsForHash().hasKey(key, field));
    }
    
    /**
     * 添加到Set
     */
    public void sAdd(String key, Object... values) {
        redisTemplate.opsForSet().add(key, values);
    }
    
    /**
     * 从Set中移除
     */
    public void sRemove(String key, Object... values) {
        redisTemplate.opsForSet().remove(key, values);
    }
    
    /**
     * 检查Set中是否存在
     */
    public boolean sIsMember(String key, Object value) {
        return Boolean.TRUE.equals(redisTemplate.opsForSet().isMember(key, value));
    }
    
    /**
     * 获取Set大小
     */
    public long sSize(String key) {
        Long size = redisTemplate.opsForSet().size(key);
        return size != null ? size : 0;
    }
    
    /**
     * 添加到List
     */
    public void lPush(String key, Object value) {
        redisTemplate.opsForList().leftPush(key, value);
    }
    
    /**
     * 从List中获取
     */
    public Object lPop(String key) {
        return redisTemplate.opsForList().leftPop(key);
    }
    
    /**
     * 获取List大小
     */
    public long lSize(String key) {
        Long size = redisTemplate.opsForList().size(key);
        return size != null ? size : 0;
    }
    
    /**
     * 获取所有键的数量
     */
    public long getTotalKeys() {
        try {
            return redisTemplate.getConnectionFactory()
                .getConnection()
                .serverCommands()
                .dbSize();
        } catch (Exception e) {
            return 0;
        }
    }
    
    /**
     * 获取指定模式的键数量
     */
    public long getKeysCount(String pattern) {
        try {
            return redisTemplate.keys(pattern).size();
        } catch (Exception e) {
            return 0;
        }
    }
    
    /**
     * 获取内存使用情况
     */
    public String getMemoryUsage() {
        try {
            // 获取Redis内存使用信息
            var connection = redisTemplate.getConnectionFactory().getConnection();
            var info = connection.serverCommands().info("memory");
            
            // 从Properties中获取内存使用信息
            String memoryUsage = info.getProperty("used_memory_human");
            return memoryUsage != null ? memoryUsage : "N/A";
        } catch (Exception e) {
            return "N/A";
        }
    }
    
    /**
     * 获取缓存命中率
     */
    public String getCacheHitRate() {
        try {
            // 获取Redis统计信息
            var connection = redisTemplate.getConnectionFactory().getConnection();
            var info = connection.serverCommands().info("stats");
            
            // 获取命中次数和未命中次数
            String hitsStr = info.getProperty("keyspace_hits");
            String missesStr = info.getProperty("keyspace_misses");
            
            if (hitsStr == null || missesStr == null) {
                return "N/A";
            }
            
            long hits = Long.parseLong(hitsStr);
            long misses = Long.parseLong(missesStr);
            
            // 如果总请求数为0，返回N/A
            if (hits + misses == 0) {
                return "N/A";
            }
            
            // 计算命中率百分比
            double hitRate = (double) hits / (hits + misses) * 100;
            return String.format("%.2f%%", hitRate);
            
        } catch (Exception e) {
            return "N/A";
        }
    }
    
    /**
     * 获取缓存统计信息
     */
    public Map<String, Object> getCacheStats() {
        Map<String, Object> stats = new HashMap<>();
        
        try {
            // 总键数
            stats.put("totalKeys", getTotalKeys());
            
            // 内存使用
            stats.put("memoryUsage", getMemoryUsage());
            
            // 各类型缓存键数
            Map<String, Long> cacheTypes = new HashMap<>();
            cacheTypes.put("posts", getKeysCount("posts:*"));
            cacheTypes.put("user", getKeysCount("user:*"));
            cacheTypes.put("comments", getKeysCount("comments:*"));
            
            stats.put("cacheTypes", cacheTypes);
            
            // 计算总缓存键数（排除系统键）
            long totalCacheKeys = cacheTypes.values().stream().mapToLong(Long::longValue).sum();
            stats.put("totalCacheKeys", totalCacheKeys);
            
            // 命中率
            stats.put("hitRate", getCacheHitRate());
            
            // 缓存状态
            stats.put("status", "active");
            stats.put("timestamp", System.currentTimeMillis());
            
        } catch (Exception e) {
            stats.put("error", "获取缓存统计失败: " + e.getMessage());
            stats.put("status", "error");
        }
        
        return stats;
    }
}


