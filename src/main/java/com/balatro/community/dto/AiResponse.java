package com.balatro.community.dto;

import lombok.Data;
import java.time.LocalDateTime;

/**
 * AI助手响应DTO
 */
@Data
public class AiResponse {
    
    private String answer;
    private String model;
    private LocalDateTime timestamp;
    private boolean success;
    private String error;
    
    // 构造函数
    public AiResponse() {}
    
    public AiResponse(String answer, String model) {
        this.answer = answer;
        this.model = model;
        this.timestamp = LocalDateTime.now();
        this.success = true;
    }
    
    public AiResponse(String error) {
        this.error = error;
        this.timestamp = LocalDateTime.now();
        this.success = false;
    }
    
}


