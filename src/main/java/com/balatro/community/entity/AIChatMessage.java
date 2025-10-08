package com.balatro.community.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * AI聊天消息实体
 */
@TableName("ai_chat_messages")
@Data
public class AIChatMessage {
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    @TableField("session_id")
    private Long sessionId;
    
    @TableField("sender_type")
    private String senderType;
    
    @TableField("content")
    private String content;
    
    @TableField("created_at")
    private LocalDateTime createdAt;
    
    @TableField("tokens_used")
    private Integer tokensUsed;
    
    @TableField("response_time_ms")
    private Long responseTimeMs;
    
    @TableField("is_helpful")
    private Boolean isHelpful;
    
    @TableField("user_feedback")
    private String userFeedback;
    
    // 消息发送者类型常量
    public static final String SENDER_USER = "USER";
    public static final String SENDER_AI = "AI";
    
    // 构造函数
    public AIChatMessage() {}
    
    public AIChatMessage(Long sessionId, String senderType, String content) {
        this.sessionId = sessionId;
        this.senderType = senderType;
        this.content = content;
        this.createdAt = LocalDateTime.now();
    }
    
    // 业务方法
    public boolean isFromUser() {
        return SENDER_USER.equals(this.senderType);
    }
    
    public boolean isFromAI() {
        return SENDER_AI.equals(this.senderType);
    }
}
