package com.balatro.community.repository;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.balatro.community.entity.AIChatSession;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.time.LocalDateTime;
import java.util.List;

/**
 * AI聊天会话Repository
 */
@Mapper
public interface AIChatSessionRepository extends BaseMapper<AIChatSession> {
    
    /**
     * 根据会话ID查找会话
     */
    @Select("SELECT * FROM ai_chat_sessions WHERE session_id = #{sessionId}")
    AIChatSession findBySessionId(@Param("sessionId") String sessionId);
    
    /**
     * 根据用户查找活跃会话
     */
    @Select("SELECT * FROM ai_chat_sessions WHERE user_id = #{userId} AND is_active = true ORDER BY updated_at DESC")
    List<AIChatSession> findActiveSessionsByUserId(@Param("userId") Long userId);
    
    /**
     * 根据用户分页查找会话
     */
    @Select("SELECT * FROM ai_chat_sessions WHERE user_id = #{userId} ORDER BY updated_at DESC")
    IPage<AIChatSession> findSessionsByUserId(Page<AIChatSession> page, @Param("userId") Long userId);
    
    /**
     * 查找用户的会话总数
     */
    @Select("SELECT COUNT(*) FROM ai_chat_sessions WHERE user_id = #{userId}")
    long countByUserId(@Param("userId") Long userId);
    
    /**
     * 查找活跃会话总数
     */
    @Select("SELECT COUNT(*) FROM ai_chat_sessions WHERE is_active = true")
    long countActiveSessions();
    
    /**
     * 查找指定时间范围内的会话
     */
    @Select("SELECT * FROM ai_chat_sessions WHERE created_at BETWEEN #{startTime} AND #{endTime}")
    List<AIChatSession> findSessionsByTimeRange(@Param("startTime") LocalDateTime startTime, 
                                               @Param("endTime") LocalDateTime endTime);
    
    /**
     * 查找用户最近的会话
     */
    @Select("SELECT * FROM ai_chat_sessions WHERE user_id = #{userId} ORDER BY updated_at DESC LIMIT #{limit}")
    List<AIChatSession> findRecentSessionsByUserId(@Param("userId") Long userId, @Param("limit") int limit);
    
    /**
     * 删除过期会话
     */
    @Select("DELETE FROM ai_chat_sessions WHERE updated_at < #{cutoffTime} AND is_active = false")
    int deleteExpiredSessions(@Param("cutoffTime") LocalDateTime cutoffTime);
}
