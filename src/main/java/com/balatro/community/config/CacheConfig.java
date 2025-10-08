package com.balatro.community.config;

import com.fasterxml.jackson.annotation.JsonAutoDetect;
import com.fasterxml.jackson.annotation.PropertyAccessor;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.jsontype.impl.LaissezFaireSubTypeValidator;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.fasterxml.jackson.datatype.jdk8.Jdk8Module;
import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.cache.RedisCacheConfiguration;
import org.springframework.data.redis.cache.RedisCacheManager;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.serializer.Jackson2JsonRedisSerializer;
import org.springframework.data.redis.serializer.RedisSerializationContext;
import org.springframework.data.redis.serializer.StringRedisSerializer;

import java.time.Duration;

/**
 * Spring Cache 配置类
 * 配置 Redis 作为缓存后端，使用 Jackson 序列化
 */
@Configuration
@EnableCaching
public class CacheConfig {
    
    /**
     * 配置 Redis CacheManager
     */
    @Bean
    public CacheManager cacheManager(RedisConnectionFactory connectionFactory) {
        // 创建 Jackson 序列化器
        Jackson2JsonRedisSerializer<Object> serializer = createJacksonSerializer();
        
        // 配置缓存序列化
        RedisSerializationContext.SerializationPair<String> keyPair = 
            RedisSerializationContext.SerializationPair.fromSerializer(new StringRedisSerializer());
        RedisSerializationContext.SerializationPair<Object> valuePair = 
            RedisSerializationContext.SerializationPair.fromSerializer(serializer);
        
        // 创建缓存配置
        RedisCacheConfiguration config = RedisCacheConfiguration.defaultCacheConfig()
            .entryTtl(Duration.ofHours(1)) // 默认过期时间 1 小时
            .serializeKeysWith(keyPair)
            .serializeValuesWith(valuePair)
            .disableCachingNullValues(); // 不缓存 null 值
        
        // 创建特定缓存的配置
        RedisCacheConfiguration postsConfig = config.entryTtl(Duration.ofMinutes(30)); // 帖子缓存 30 分钟
        RedisCacheConfiguration systemConfigCache = config.entryTtl(Duration.ofHours(24)); // 系统配置缓存 24 小时
        
        return RedisCacheManager.builder(connectionFactory)
            .cacheDefaults(config)
            .withCacheConfiguration("posts", postsConfig)
            .withCacheConfiguration("system_config", systemConfigCache)
            .build();
    }
    
    /**
     * 创建 Jackson 序列化器配置
     */
    private Jackson2JsonRedisSerializer<Object> createJacksonSerializer() {
        // 创建 ObjectMapper
        ObjectMapper mapper = createObjectMapper();
        
        // 使用带 ObjectMapper 的构造函数创建序列化器
        return new Jackson2JsonRedisSerializer<>(mapper, Object.class);
    }
    
    /**
     * 创建并配置 ObjectMapper
     */
    private ObjectMapper createObjectMapper() {
        ObjectMapper mapper = new ObjectMapper();
        
        // 设置可见性
        mapper.setVisibility(PropertyAccessor.ALL, JsonAutoDetect.Visibility.ANY);
        
        // 激活默认类型信息，用于多态类型处理
        mapper.activateDefaultTyping(
            LaissezFaireSubTypeValidator.instance, 
            ObjectMapper.DefaultTyping.NON_FINAL
        );
        
        // 配置反序列化特性
        mapper.configure(DeserializationFeature.USE_LONG_FOR_INTS, true);
        mapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
        mapper.configure(DeserializationFeature.READ_UNKNOWN_ENUM_VALUES_AS_NULL, true);
        
        // 配置序列化特性
        mapper.configure(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS, false);
        mapper.configure(SerializationFeature.FAIL_ON_EMPTY_BEANS, false);
        
        // 注册模块
        mapper.registerModule(new JavaTimeModule()); // 支持 Java 8 时间 API
        mapper.registerModule(new Jdk8Module());     // 支持 Java 8 Optional 等
        
        return mapper;
    }
}

