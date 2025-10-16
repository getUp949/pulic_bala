package com.balatro.community.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.balatro.community.entity.Post;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 帖子数据访问层
 */
@Mapper
public interface PostMapper extends BaseMapper<Post> {
    
    /**
     * 根据作者查找帖子
     */
    Page<Post> findByAuthorOrderByCreatedAtDesc(Page<Post> page, @Param("authorId") Long authorId);
    
    /**
     * 根据分类查找帖子
     */
    Page<Post> findByCategoryOrderByCreatedAtDesc(Page<Post> page, @Param("category") String category);
    
    /**
     * 查找置顶帖子
     */
    List<Post> findPinnedPosts();
    
    /**
     * 根据标题或内容搜索帖子
     */
    Page<Post> searchPosts(Page<Post> page, @Param("keyword") String keyword);
    
    /**
     * 根据投票分数排序查找帖子
     */
    Page<Post> findAllByOrderByVoteScoreDescCreatedAtDesc(Page<Post> page);
    
    /**
     * 根据创建时间排序查找帖子
     */
    Page<Post> findAllByOrderByCreatedAtDesc(Page<Post> page);
    
    /**
     * 查找热门帖子
     */
    Page<Post> findPopularPosts(Page<Post> page, @Param("minScore") Integer minScore);
    
    /**
     * 根据分类和投票分数排序查找帖子
     */
    Page<Post> findByCategoryOrderByVoteScoreDescCreatedAtDesc(Page<Post> page, @Param("category") String category);
    
    /**
     * 统计用户的帖子数量
     */
    long countByAuthor(@Param("authorId") Long authorId);
    
    /**
     * 统计分类的帖子数量
     */
    long countByCategory(@Param("category") String category);
    
    
    /**
     * 统计指定时间范围内的帖子数量
     */
    @Select("SELECT COUNT(*) FROM posts WHERE created_at >= #{startTime} AND created_at <= #{endTime}")
    long countByDateRange(@Param("startTime") LocalDateTime startTime, @Param("endTime") LocalDateTime endTime);
    
    /**
     * 统计置顶帖子数量
     */
    @Select("SELECT COUNT(*) FROM posts WHERE is_pinned = true")
    long countPinnedPosts();
    
    /**
     * 根据ID列表查找帖子
     */
    Page<Post> findPostsByIds(Page<Post> page, @Param("postIds") List<Long> postIds);
    
    /**
     * 根据ID查找帖子详情（包含作者信息）
     */
    Post findPostByIdWithAuthor(@Param("id") Long id);
    
    /**
     * 统计热门帖子数量（投票分数大于10）
     */
    @Select("SELECT COUNT(*) FROM posts WHERE vote_score > 10")
    long countHotPosts();
    
    /**
     * 统计高投票帖子数量（投票分数大于50）
     */
    @Select("SELECT COUNT(*) FROM posts WHERE vote_score > 50")
    long countTopVotedPosts();
}
