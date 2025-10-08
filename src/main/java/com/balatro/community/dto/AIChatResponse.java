package com.balatro.community.dto;

import lombok.Data;
import java.time.LocalDateTime;

/**
 * AI聊天响应DTO
 */
@Data
public class AIChatResponse {
    
    private String message;
    private String sessionId;
    private String timestamp;
    private Integer tokensUsed;
    private Long responseTimeMs;
    private String messageId;
    private String[] suggestions;
    private String analysis;
    private String strategy;
    
    // 构造函数
    public AIChatResponse() {}
    
    public AIChatResponse(String message, String sessionId) {
        this.message = message;
        this.sessionId = sessionId;
        this.timestamp = LocalDateTime.now().toString();
    }
    
}
