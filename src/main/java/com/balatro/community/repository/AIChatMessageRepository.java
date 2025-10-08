package com.balatro.community.repository;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.balatro.community.entity.AIChatMessage;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.time.LocalDateTime;
import java.util.List;

/**
 * AI聊天消息Repository
 */
@Mapper
public interface AIChatMessageRepository extends BaseMapper<AIChatMessage> {
    
    /**
     * 根据会话查找消息
     */
    @Select("SELECT * FROM ai_chat_messages WHERE session_id = #{sessionId} ORDER BY created_at ASC")
    List<AIChatMessage> findBySessionId(@Param("sessionId") Long sessionId);
    
    /**
     * 查找会话的消息总数
     */
    @Select("SELECT COUNT(*) FROM ai_chat_messages WHERE session_id = #{sessionId}")
    long countBySessionId(@Param("sessionId") Long sessionId);
    
    /**
     * 查找AI消息总数
     */
    @Select("SELECT COUNT(*) FROM ai_chat_messages WHERE sender_type = #{senderType}")
    long countBySenderType(@Param("senderType") String senderType);
    
    /**
     * 查找用户的总消息数
     */
    @Select("SELECT COUNT(m.*) FROM ai_chat_messages m JOIN ai_chat_sessions s ON m.session_id = s.id WHERE s.user_id = #{userId}")
    long countByUserId(@Param("userId") Long userId);
    
    /**
     * 查找用户的总AI消息数
     */
    @Select("SELECT COUNT(m.*) FROM ai_chat_messages m JOIN ai_chat_sessions s ON m.session_id = s.id WHERE s.user_id = #{userId} AND m.sender_type = 'AI'")
    long countAIMessagesByUserId(@Param("userId") Long userId);
    
    /**
     * 查找指定时间范围内的消息
     */
    @Select("SELECT * FROM ai_chat_messages WHERE created_at BETWEEN #{startTime} AND #{endTime}")
    List<AIChatMessage> findMessagesByTimeRange(@Param("startTime") LocalDateTime startTime, 
                                               @Param("endTime") LocalDateTime endTime);
    
    /**
     * 查找包含特定关键词的消息
     */
    @Select("SELECT * FROM ai_chat_messages WHERE LOWER(content) LIKE LOWER(CONCAT('%', #{keyword}, '%'))")
    List<AIChatMessage> findMessagesByKeyword(@Param("keyword") String keyword);
    
    /**
     * 查找用户的有用消息统计
     */
    @Select("SELECT COUNT(m.*) FROM ai_chat_messages m JOIN ai_chat_sessions s ON m.session_id = s.id WHERE s.user_id = #{userId} AND m.is_helpful = true")
    long countHelpfulMessagesByUserId(@Param("userId") Long userId);
    
    /**
     * 查找平均响应时间
     */
    @Select("SELECT AVG(response_time_ms) FROM ai_chat_messages WHERE sender_type = 'AI' AND response_time_ms IS NOT NULL")
    Double findAverageResponseTime();
    
    /**
     * 查找总token使用量
     */
    @Select("SELECT SUM(tokens_used) FROM ai_chat_messages WHERE tokens_used IS NOT NULL")
    Long findTotalTokensUsed();
    
    /**
     * 查找用户的总token使用量
     */
    @Select("SELECT SUM(m.tokens_used) FROM ai_chat_messages m JOIN ai_chat_sessions s ON m.session_id = s.id WHERE s.user_id = #{userId} AND m.tokens_used IS NOT NULL")
    Long findTotalTokensUsedByUserId(@Param("userId") Long userId);
    
    /**
     * 删除会话的所有消息
     */
    @Select("DELETE FROM ai_chat_messages WHERE session_id = #{sessionId}")
    int deleteBySessionId(@Param("sessionId") Long sessionId);
    
    /**
     * 删除过期消息
     */
    @Select("DELETE FROM ai_chat_messages WHERE created_at < #{cutoffTime}")
    int deleteExpiredMessages(@Param("cutoffTime") LocalDateTime cutoffTime);
}
