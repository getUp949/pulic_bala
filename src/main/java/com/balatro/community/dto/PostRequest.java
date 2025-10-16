package com.balatro.community.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.List;

/**
 * 帖子请求DTO
 */
@Data
public class PostRequest {
    
    @NotBlank(message = "标题不能为空")
    @Size(max = 200, message = "标题长度不能超过200个字符")
    private String title;
    
    @NotBlank(message = "内容不能为空")
    private String content;
    
    private String category = "general";
    
    private List<String> images; // 图片URL列表
    
    // 构造函数
    public PostRequest() {}
    
    public PostRequest(String title, String content, String category) {
        this.title = title;
        this.content = content;
        this.category = category;
    }
    
    public PostRequest(String title, String content, String category, List<String> images) {
        this.title = title;
        this.content = content;
        this.category = category;
        this.images = images;
    }
    
}


