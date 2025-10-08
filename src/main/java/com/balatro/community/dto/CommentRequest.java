package com.balatro.community.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 评论请求DTO
 */
@Data
public class CommentRequest {
    
    @NotBlank(message = "评论内容不能为空")
    private String content;
    
    private Long parentId; // 父评论ID，用于嵌套评论
    
    // 构造函数
    public CommentRequest() {}
    
    public CommentRequest(String content, Long parentId) {
        this.content = content;
        this.parentId = parentId;
    }
    
}


