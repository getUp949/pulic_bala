package com.balatro.community.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * AI助手请求DTO
 */
@Data
public class AiRequest {
    
    @NotBlank(message = "问题不能为空")
    private String question;
    
    private String context; // 上下文信息
    
    private String model = "gpt-3.5-turbo"; // AI模型
    
    // 构造函数
    public AiRequest() {}
    
    public AiRequest(String question, String context) {
        this.question = question;
        this.context = context;
    }
    
    public AiRequest(String question, String context, String model) {
        this.question = question;
        this.context = context;
        this.model = model;
    }
    
}


