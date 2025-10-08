package com.balatro.community.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * AI聊天会话实体
 */
@TableName("ai_chat_sessions")
@Data
public class AIChatSession {
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    @TableField("session_id")
    private String sessionId;
    
    @TableField("user_id")
    private Long userId;
    
    @TableField(exist = false)
    @JsonIgnore
    private User user;
    
    @TableField("title")
    private String title;
    
    @TableField("created_at")
    private LocalDateTime createdAt;
    
    @TableField("updated_at")
    private LocalDateTime updatedAt;
    
    @TableField("is_active")
    private Boolean isActive = true;
    
    @TableField(exist = false)
    private List<AIChatMessage> messages = new ArrayList<>();
    
    // 构造函数
    public AIChatSession() {}
    
    public AIChatSession(String sessionId, Long userId) {
        this.sessionId = sessionId;
        this.userId = userId;
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }
    
    // 业务方法
    public void addMessage(AIChatMessage message) {
        messages.add(message);
        message.setSessionId(this.id);
    }
    
    public int getMessageCount() {
        return messages != null ? messages.size() : 0;
    }
    
    public AIChatMessage getLastMessage() {
        if (messages == null || messages.isEmpty()) {
            return null;
        }
        return messages.get(messages.size() - 1);
    }
}
