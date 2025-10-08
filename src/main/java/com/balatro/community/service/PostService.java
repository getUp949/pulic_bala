package com.balatro.community.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.balatro.community.entity.Post;
import com.balatro.community.entity.User;
import com.balatro.community.mapper.PostMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 帖子服务类
 */
@Service
@Transactional
public class PostService extends ServiceImpl<PostMapper, Post> {
    
    @Autowired
    private UserService userService;
    
    @Autowired
    private PostTagService postTagService;
    
    /**
     * 创建帖子
     */
    @CacheEvict(value = "posts", allEntries = true)
    public Post createPost(String title, String content, String category, Long authorId) {
        return createPost(title, content, category, authorId, null);
    }
    
    /**
     * 创建帖子（带标签）
     */
    @CacheEvict(value = "posts", allEntries = true)
    public Post createPost(String title, String content, String category, Long authorId, List<String> tags) {
        User author = userService.findById(authorId);
        if (author == null) {
            throw new RuntimeException("用户不存在");
        }
        
        Post post = new Post();
        post.setTitle(title);
        post.setContent(content);
        post.setCategory(category);
        post.setAuthorId(authorId);
        post.setVoteScore(0);
        post.setCommentCount(0);
        post.setViewCount(0);
        post.setIsPinned(false);
        
        save(post);
        
        // 添加标签
        if (tags != null && !tags.isEmpty()) {
            postTagService.addTagsToPost(post.getId(), tags);
        }
        
        return post;
    }
    
    /**
     * 根据ID获取帖子
     */
    @Cacheable(value = "posts", key = "#id")
    public Post getPostById(Long id) {
        Post post = getById(id);
        if (post != null) {
            // 增加浏览量
            incrementViewCount(id);
        }
        return post;
    }
    
    /**
     * 分页获取所有帖子（按创建时间排序）
     */
    @Cacheable(value = "posts", key = "#page + '-' + #size")
    public Page<Post> getAllPosts(int page, int size) {
        Page<Post> pageParam = new Page<>(page, size);
        return baseMapper.findAllByOrderByCreatedAtDesc(pageParam);
    }
    
    /**
     * 分页获取所有帖子（按投票分数排序）
     */
    @Cacheable(value = "posts", key = "'hot-' + #page + '-' + #size")
    public Page<Post> getHotPosts(int page, int size) {
        Page<Post> pageParam = new Page<>(page, size);
        return baseMapper.findAllByOrderByVoteScoreDescCreatedAtDesc(pageParam);
    }
    
    /**
     * 根据分类获取帖子
     */
    @Cacheable(value = "posts", key = "#category + '-' + #page + '-' + #size")
    public Page<Post> getPostsByCategory(String category, int page, int size) {
        Page<Post> pageParam = new Page<>(page, size);
        return baseMapper.findByCategoryOrderByCreatedAtDesc(pageParam, category);
    }
    
    /**
     * 根据作者获取帖子
     */
    public Page<Post> getPostsByAuthor(Long authorId, int page, int size) {
        Page<Post> pageParam = new Page<>(page, size);
        return baseMapper.findByAuthorOrderByCreatedAtDesc(pageParam, authorId);
    }
    
    /**
     * 搜索帖子
     */
    public Page<Post> searchPosts(String keyword, int page, int size) {
        Page<Post> pageParam = new Page<>(page, size);
        return baseMapper.searchPosts(pageParam, keyword);
    }
    
    /**
     * 根据标签获取帖子
     */
    @Cacheable(value = "posts", key = "'tag-' + #tagName + '-' + #page + '-' + #size")
    public Page<Post> getPostsByTag(String tagName, int page, int size) {
        List<Long> postIds = postTagService.getPostIdsByTagName(tagName);
        if (postIds.isEmpty()) {
            return new Page<>(page, size);
        }
        
        Page<Post> pageParam = new Page<>(page, size);
        return baseMapper.findPostsByIds(pageParam, postIds);
    }
    
    /**
     * 根据多个标签获取帖子（交集）
     */
    public Page<Post> getPostsByTags(List<String> tagNames, int page, int size) {
        if (tagNames == null || tagNames.isEmpty()) {
            return new Page<>(page, size);
        }
        
        List<Long> postIds = postTagService.getPostIdsByTagNames(tagNames, tagNames.size());
        if (postIds.isEmpty()) {
            return new Page<>(page, size);
        }
        
        Page<Post> pageParam = new Page<>(page, size);
        return baseMapper.findPostsByIds(pageParam, postIds);
    }
    
    /**
     * 获取置顶帖子
     */
    @Cacheable(value = "posts", key = "'pinned'")
    public List<Post> getPinnedPosts() {
        return baseMapper.findPinnedPosts();
    }
    
    /**
     * 获取热门帖子
     */
    public Page<Post> getPopularPosts(Integer minScore, int page, int size) {
        Page<Post> pageParam = new Page<>(page, size);
        return baseMapper.findPopularPosts(pageParam, minScore);
    }
    
    /**
     * 更新帖子
     */
    @CacheEvict(value = "posts", allEntries = true)
    public Post updatePost(Long id, String title, String content, String category) {
        return updatePost(id, title, content, category, null);
    }
    
    /**
     * 更新帖子（带标签）
     */
    @CacheEvict(value = "posts", allEntries = true)
    public Post updatePost(Long id, String title, String content, String category, List<String> tags) {
        Post post = getById(id);
        if (post == null) {
            throw new RuntimeException("帖子不存在");
        }
        
        post.setTitle(title);
        post.setContent(content);
        post.setCategory(category);
        
        updateById(post);
        
        // 更新标签
        if (tags != null) {
            postTagService.updatePostTags(id, tags);
        }
        
        return post;
    }
    
    /**
     * 删除帖子
     */
    @CacheEvict(value = "posts", allEntries = true)
    public void deletePost(Long id) {
        Post post = getById(id);
        if (post == null) {
            throw new RuntimeException("帖子不存在");
        }
        
        removeById(id);
    }
    
    /**
     * 增加浏览量
     */
    public void incrementViewCount(Long id) {
        Post post = getById(id);
        if (post != null) {
            post.setViewCount(post.getViewCount() + 1);
            updateById(post);
        }
    }
    
    
    /**
     * 置顶/取消置顶帖子
     */
    @CacheEvict(value = "posts", allEntries = true)
    public void togglePin(Long id) {
        Post post = getById(id);
        if (post != null) {
            post.setIsPinned(!post.getIsPinned());
            updateById(post);
        }
    }
    
    /**
     * 统计用户的帖子数量
     */
    public long countPostsByAuthor(Long authorId) {
        return baseMapper.countByAuthor(authorId);
    }
    
    /**
     * 统计分类的帖子数量
     */
    public long countPostsByCategory(String category) {
        return baseMapper.countByCategory(category);
    }
}
