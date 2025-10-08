package com.balatro.community.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.balatro.community.entity.Comment;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 评论数据访问层
 */
@Mapper
public interface CommentMapper extends BaseMapper<Comment> {
    
    /**
     * 根据帖子查找评论（只查找顶级评论）
     */
    @Select("SELECT * FROM comments WHERE post_id = #{postId} AND parent_id IS NULL ORDER BY created_at DESC")
    Page<Comment> findByPostAndParentIsNullOrderByCreatedAtDesc(Page<Comment> page, @Param("postId") Long postId);
    
    /**
     * 根据帖子查找所有评论（包含作者信息）
     */
    @Select("SELECT c.*, u.username as author_username, u.avatar_url as author_avatar_url " +
            "FROM comments c " +
            "LEFT JOIN users u ON c.author_id = u.id " +
            "WHERE c.post_id = #{postId} " +
            "ORDER BY c.created_at DESC")
    Page<Comment> findByPostOrderByCreatedAtDesc(Page<Comment> page, @Param("postId") Long postId);
    
    /**
     * 根据帖子查找所有评论（包含作者信息和父评论信息）
     */
    @Select("SELECT c.*, " +
            "u.username as author_username, u.avatar_url as author_avatar_url, " +
            "p.id as parent_id, p.author_id as parent_author_id, p.content as parent_content, " +
            "pu.username as parent_author_username " +
            "FROM comments c " +
            "LEFT JOIN users u ON c.author_id = u.id " +
            "LEFT JOIN comments p ON c.parent_id = p.id " +
            "LEFT JOIN users pu ON p.author_id = pu.id " +
            "WHERE c.post_id = #{postId} " +
            "ORDER BY c.created_at DESC")
    Page<Comment> findByPostWithParentInfo(Page<Comment> page, @Param("postId") Long postId);
    
    /**
     * 根据作者查找评论
     */
    @Select("SELECT * FROM comments WHERE author_id = #{authorId} ORDER BY created_at DESC")
    Page<Comment> findByAuthorOrderByCreatedAtDesc(Page<Comment> page, @Param("authorId") Long authorId);
    
    /**
     * 根据父评论查找回复
     */
    @Select("SELECT * FROM comments WHERE parent_id = #{parentId} ORDER BY created_at ASC")
    List<Comment> findByParentOrderByCreatedAtAsc(@Param("parentId") Long parentId);
    
    /**
     * 统计帖子的评论数量
     */
    @Select("SELECT COUNT(*) FROM comments WHERE post_id = #{postId}")
    long countByPost(@Param("postId") Long postId);
    
    /**
     * 统计用户的评论数量
     */
    @Select("SELECT COUNT(*) FROM comments WHERE author_id = #{authorId}")
    long countByAuthor(@Param("authorId") Long authorId);
    
    /**
     * 根据内容搜索评论
     */
    @Select("SELECT * FROM comments WHERE LOWER(content) LIKE LOWER(CONCAT('%', #{keyword}, '%')) ORDER BY created_at DESC")
    Page<Comment> searchComments(Page<Comment> page, @Param("keyword") String keyword);
    
    /**
     * 查找热门评论（投票分数大于指定值）
     */
    @Select("SELECT * FROM comments WHERE vote_score > #{minScore} ORDER BY vote_score DESC, created_at DESC")
    Page<Comment> findPopularComments(Page<Comment> page, @Param("minScore") Integer minScore);
    
    
    /**
     * 统计指定时间范围内的评论数量
     */
    @Select("SELECT COUNT(*) FROM comments WHERE created_at >= #{startTime} AND created_at <= #{endTime}")
    long countByDateRange(@Param("startTime") LocalDateTime startTime, @Param("endTime") LocalDateTime endTime);
    
    /**
     * 统计顶级评论数量
     */
    @Select("SELECT COUNT(*) FROM comments WHERE parent_id IS NULL")
    long countTopLevelComments();
    
    /**
     * 统计回复数量
     */
    @Select("SELECT COUNT(*) FROM comments WHERE parent_id IS NOT NULL")
    long countReplies();
}
