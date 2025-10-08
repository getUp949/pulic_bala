package com.balatro.community.service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.balatro.community.entity.PostTag;
import com.balatro.community.mapper.PostTagMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 帖子标签服务类
 */
@Service
@Transactional
public class PostTagService extends ServiceImpl<PostTagMapper, PostTag> {
    
    @Autowired
    private PostTagMapper postTagMapper;
    
    /**
     * 为帖子添加标签
     */
    @CacheEvict(value = "tags", allEntries = true)
    public void addTagsToPost(Long postId, List<String> tagNames) {
        if (tagNames == null || tagNames.isEmpty()) {
            return;
        }
        
        for (String tagName : tagNames) {
            if (tagName != null && !tagName.trim().isEmpty()) {
                // 检查是否已存在相同的标签
                PostTag existingTag = postTagMapper.findByPostIdAndTagName(postId, tagName.trim());
                if (existingTag == null) {
                    PostTag postTag = new PostTag(postId, tagName.trim());
                    save(postTag);
                }
            }
        }
    }
    
    /**
     * 更新帖子的标签
     */
    @CacheEvict(value = "tags", allEntries = true)
    public void updatePostTags(Long postId, List<String> tagNames) {
        // 先删除该帖子的所有标签
        removeTagsByPostId(postId);
        // 再添加新标签
        addTagsToPost(postId, tagNames);
    }
    
    /**
     * 根据帖子ID获取所有标签
     */
    @Cacheable(value = "tags", key = "'post-' + #postId")
    public List<PostTag> getTagsByPostId(Long postId) {
        return postTagMapper.findByPostId(postId);
    }
    
    /**
     * 根据标签名获取所有帖子ID
     */
    @Cacheable(value = "tags", key = "'tag-' + #tagName")
    public List<Long> getPostIdsByTagName(String tagName) {
        return postTagMapper.findPostIdsByTagName(tagName);
    }
    
    /**
     * 获取热门标签（按使用次数排序）
     */
    @Cacheable(value = "tags", key = "'popular'")
    public List<Map<String, Object>> getPopularTags(int limit) {
        return postTagMapper.findPopularTags(limit);
    }
    
    /**
     * 获取所有标签
     */
    @Cacheable(value = "tags", key = "'all'")
    public List<String> getAllTagNames() {
        return postTagMapper.findAllTagNames();
    }
    
    /**
     * 根据帖子ID删除所有标签
     */
    @CacheEvict(value = "tags", allEntries = true)
    public void removeTagsByPostId(Long postId) {
        postTagMapper.deleteByPostId(postId);
    }
    
    /**
     * 删除特定标签
     */
    @CacheEvict(value = "tags", allEntries = true)
    public void removeTag(Long postId, String tagName) {
        postTagMapper.deleteByPostIdAndTagName(postId, tagName);
    }
    
    /**
     * 统计标签使用次数
     */
    @Cacheable(value = "tags", key = "'count-' + #tagName")
    public long countPostsByTagName(String tagName) {
        return postTagMapper.countPostsByTagName(tagName);
    }
    
    /**
     * 搜索标签
     */
    public List<String> searchTags(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return getAllTagNames();
        }
        return postTagMapper.searchTagNames(keyword.trim());
    }
    
    /**
     * 获取帖子的标签名称列表
     */
    public List<String> getTagNamesByPostId(Long postId) {
        List<PostTag> tags = getTagsByPostId(postId);
        return tags.stream()
                .map(PostTag::getTagName)
                .collect(Collectors.toList());
    }
    
    /**
     * 根据多个标签名获取帖子ID（交集）
     */
    public List<Long> getPostIdsByTagNames(List<String> tagNames, int tagCount) {
        return postTagMapper.findPostIdsByTagNames(tagNames, tagCount);
    }
}
