package com.balatro.community.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.CacheManager;
import org.springframework.stereotype.Service;

/**
 * 帖子缓存服务类
 * 用于管理帖子相关的缓存清除
 */
@Service
public class PostCacheService {
    
    @Autowired
    private CacheManager cacheManager;
    
    /**
     * 清除帖子相关的所有缓存
     */
    public void evictPostCaches() {
        if (cacheManager.getCache("posts") != null) {
            cacheManager.getCache("posts").clear();
        }
    }
    
    /**
     * 清除评论相关的所有缓存
     */
    public void evictCommentCaches() {
        if (cacheManager.getCache("comments") != null) {
            cacheManager.getCache("comments").clear();
        }
    }
    
    /**
     * 清除投票相关的所有缓存
     */
    public void evictVoteCaches() {
        if (cacheManager.getCache("votes") != null) {
            cacheManager.getCache("votes").clear();
        }
    }
    
    /**
     * 清除所有相关缓存
     */
    public void evictAllCaches() {
        evictPostCaches();
        evictCommentCaches();
        evictVoteCaches();
    }
}




