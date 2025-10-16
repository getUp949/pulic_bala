package com.balatro.community.entity;

import com.baomidou.mybatisplus.annotation.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * 帖子实体类
 */
@TableName("posts")
@Data
public class Post {
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    @NotBlank(message = "标题不能为空")
    @Size(max = 200, message = "标题长度不能超过200个字符")
    private String title;
    
    @NotBlank(message = "内容不能为空")
    private String content;
    
    @TableField("author_id")
    private Long authorId;
    
    private String category = "general";
    
    @TableField("vote_score")
    private Integer voteScore = 0;
    
    @TableField("comment_count")
    private Integer commentCount = 0;
    
    @TableField("view_count")
    private Integer viewCount = 0;
    
    @TableField("is_pinned")
    private Boolean isPinned = false;
    
    // 图片列表 - 通过关联查询获取
    @TableField(exist = false)
    private List<PostImage> images;
    
    @TableField(value = "created_at", fill = FieldFill.INSERT)
    private LocalDateTime createdAt;
    
    @TableField(value = "updated_at", fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;
    
    // 关联关系 - MyBatis-Plus中不需要在实体类中定义关联关系
    @TableField(exist = false)
    private User author;
    
    @TableField(exist = false)
    private List<Comment> comments = new ArrayList<>();
    
    @TableField(exist = false)
    private List<Vote> votes = new ArrayList<>();
    
    
    // 构造函数
    public Post() {}
    
    public Post(String title, String content, Long authorId) {
        this.title = title;
        this.content = content;
        this.authorId = authorId;
    }
    
    
    @Override
    public String toString() {
        return "Post{" +
                "id=" + id +
                ", title='" + title + '\'' +
                ", author=" + (author != null ? author.getUsername() : null) +
                ", category='" + category + '\'' +
                ", voteScore=" + voteScore +
                ", commentCount=" + commentCount +
                ", createdAt=" + createdAt +
                '}';
    }
}


