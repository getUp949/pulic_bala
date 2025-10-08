package com.balatro.community.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.balatro.community.entity.Vote;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 投票数据访问层
 */
@Mapper
public interface VoteMapper extends BaseMapper<Vote> {
    
    /**
     * 根据用户和帖子查找投票
     */
    @Select("SELECT * FROM votes WHERE user_id = #{userId} AND post_id = #{postId}")
    Vote findByUserAndPost(@Param("userId") Long userId, @Param("postId") Long postId);
    
    /**
     * 根据用户和评论查找投票
     */
    @Select("SELECT * FROM votes WHERE user_id = #{userId} AND comment_id = #{commentId}")
    Vote findByUserAndComment(@Param("userId") Long userId, @Param("commentId") Long commentId);
    
    /**
     * 根据帖子查找所有投票
     */
    @Select("SELECT * FROM votes WHERE post_id = #{postId}")
    List<Vote> findByPost(@Param("postId") Long postId);
    
    /**
     * 根据评论查找所有投票
     */
    @Select("SELECT * FROM votes WHERE comment_id = #{commentId}")
    List<Vote> findByComment(@Param("commentId") Long commentId);
    
    /**
     * 根据用户查找所有投票
     */
    @Select("SELECT * FROM votes WHERE user_id = #{userId}")
    List<Vote> findByUser(@Param("userId") Long userId);
    
    /**
     * 统计帖子的点赞数量
     */
    @Select("SELECT COUNT(*) FROM votes WHERE post_id = #{postId} AND vote_type = 1")
    long countUpvotesByPost(@Param("postId") Long postId);
    
    /**
     * 统计帖子的点踩数量
     */
    @Select("SELECT COUNT(*) FROM votes WHERE post_id = #{postId} AND vote_type = -1")
    long countDownvotesByPost(@Param("postId") Long postId);
    
    /**
     * 统计评论的点赞数量
     */
    @Select("SELECT COUNT(*) FROM votes WHERE comment_id = #{commentId} AND vote_type = 1")
    long countUpvotesByComment(@Param("commentId") Long commentId);
    
    /**
     * 统计评论的点踩数量
     */
    @Select("SELECT COUNT(*) FROM votes WHERE comment_id = #{commentId} AND vote_type = -1")
    long countDownvotesByComment(@Param("commentId") Long commentId);
    
    /**
     * 检查用户是否对帖子投过票
     */
    @Select("SELECT COUNT(*) > 0 FROM votes WHERE user_id = #{userId} AND post_id = #{postId}")
    boolean existsByUserAndPost(@Param("userId") Long userId, @Param("postId") Long postId);
    
    /**
     * 检查用户是否对评论投过票
     */
    @Select("SELECT COUNT(*) > 0 FROM votes WHERE user_id = #{userId} AND comment_id = #{commentId}")
    boolean existsByUserAndComment(@Param("userId") Long userId, @Param("commentId") Long commentId);
    
    /**
     * 统计总点赞数量
     */
    @Select("SELECT COUNT(*) FROM votes WHERE vote_type = 1")
    long countUpvotes();
    
    /**
     * 统计总点踩数量
     */
    @Select("SELECT COUNT(*) FROM votes WHERE vote_type = -1")
    long countDownvotes();
}
