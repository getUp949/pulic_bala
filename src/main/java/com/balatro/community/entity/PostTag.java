package com.balatro.community.entity;

import com.baomidou.mybatisplus.annotation.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 帖子标签实体类
 */
@TableName("post_tags")
@Data
public class PostTag {
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    @TableField("post_id")
    private Long postId;
    
    @NotBlank(message = "标签名不能为空")
    @Size(max = 50, message = "标签名长度不能超过50个字符")
    @TableField("tag_name")
    private String tagName;
    
    @TableField(value = "created_at", fill = FieldFill.INSERT)
    private LocalDateTime createdAt;
    
    // 关联关系 - MyBatis-Plus中不需要在实体类中定义关联关系
    @TableField(exist = false)
    private Post post;
    
    // 构造函数
    public PostTag() {}
    
    public PostTag(Long postId, String tagName) {
        this.postId = postId;
        this.tagName = tagName;
    }
    
    
    @Override
    public String toString() {
        return "PostTag{" +
                "id=" + id +
                ", post=" + (post != null ? post.getId() : null) +
                ", tagName='" + tagName + '\'' +
                ", createdAt=" + createdAt +
                '}';
    }
}


