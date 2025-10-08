package com.balatro.community.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * AI聊天请求DTO
 */
@Data
public class AIChatRequest {
    
    @NotBlank(message = "消息内容不能为空")
    private String message;
    
    @NotBlank(message = "会话ID不能为空")
    private String sessionId;
    
    private String timestamp;
    
    private String context;
    
    private String gameState;
    
    private String[] cards;
    
    // 构造函数
    public AIChatRequest() {}
    
    public AIChatRequest(String message, String sessionId) {
        this.message = message;
        this.sessionId = sessionId;
        this.timestamp = LocalDateTime.now().toString();
    }
    
}
