package com.balatro.community.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.balatro.community.entity.Comment;
import com.balatro.community.entity.Post;
import com.balatro.community.entity.User;
import com.balatro.community.mapper.CommentMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 评论服务类
 */
@Service
@Transactional
public class CommentService extends ServiceImpl<CommentMapper, Comment> {
    
    @Autowired
    private PostService postService;
    
    @Autowired
    private UserService userService;
    
    @Autowired
    private PostCacheService postCacheService;
    
    /**
     * 创建评论
     */
    public Comment createComment(Long postId, String content, Long authorId, Long parentId) {
        Post post = postService.getById(postId);
        if (post == null) {
            throw new RuntimeException("帖子不存在");
        }
        
        User author = userService.findById(authorId);
        if (author == null) {
            throw new RuntimeException("用户不存在");
        }
        
        Comment comment = new Comment();
        comment.setPostId(postId);
        comment.setAuthorId(authorId);
        comment.setContent(content);
        comment.setParentId(parentId);
        comment.setVoteScore(0);
        
        save(comment);
        
        // 清除相关缓存
        postCacheService.evictAllCaches();
        
        return comment;
    }
    
    /**
     * 根据ID获取评论
     */
    @Cacheable(value = "comments", key = "#id")
    public Comment getCommentById(Long id) {
        return getById(id);
    }
    
    /**
     * 根据帖子获取评论（分页）
     */
    @Cacheable(value = "comments", key = "#postId + '-' + #page + '-' + #size")
    public Page<Comment> getCommentsByPost(Long postId, int page, int size) {
        Page<Comment> pageParam = new Page<>(page, size);
        return baseMapper.findByPostWithParentInfo(pageParam, postId);
    }
    
    /**
     * 根据帖子获取顶级评论（分页）
     */
    @Cacheable(value = "comments", key = "#postId + '-top-' + #page + '-' + #size")
    public Page<Comment> getTopCommentsByPost(Long postId, int page, int size) {
        Page<Comment> pageParam = new Page<>(page, size);
        return baseMapper.findByPostAndParentIsNullOrderByCreatedAtDesc(pageParam, postId);
    }
    
    /**
     * 根据作者获取评论
     */
    public Page<Comment> getCommentsByAuthor(Long authorId, int page, int size) {
        Page<Comment> pageParam = new Page<>(page, size);
        return baseMapper.findByAuthorOrderByCreatedAtDesc(pageParam, authorId);
    }
    
    /**
     * 根据父评论获取回复
     */
    public List<Comment> getRepliesByParent(Long parentId) {
        return baseMapper.findByParentOrderByCreatedAtAsc(parentId);
    }
    
    /**
     * 搜索评论
     */
    public Page<Comment> searchComments(String keyword, int page, int size) {
        Page<Comment> pageParam = new Page<>(page, size);
        return baseMapper.searchComments(pageParam, keyword);
    }
    
    /**
     * 获取热门评论
     */
    public Page<Comment> getPopularComments(Integer minScore, int page, int size) {
        Page<Comment> pageParam = new Page<>(page, size);
        return baseMapper.findPopularComments(pageParam, minScore);
    }
    
    /**
     * 更新评论
     */
    @CacheEvict(value = "comments", allEntries = true)
    public Comment updateComment(Long id, String content) {
        Comment comment = getById(id);
        if (comment == null) {
            throw new RuntimeException("评论不存在");
        }
        
        comment.setContent(content);
        updateById(comment);
        return comment;
    }
    
    /**
     * 删除评论
     */
    public void deleteComment(Long id) {
        Comment comment = getById(id);
        if (comment == null) {
            throw new RuntimeException("评论不存在");
        }
        
        
        removeById(id);
        
        // 清除相关缓存
        postCacheService.evictAllCaches();
    }
    
    
    /**
     * 统计帖子的评论数量
     */
    public long countCommentsByPost(Long postId) {
        return baseMapper.countByPost(postId);
    }
    
    /**
     * 统计用户的评论数量
     */
    public long countCommentsByAuthor(Long authorId) {
        return baseMapper.countByAuthor(authorId);
    }
}
