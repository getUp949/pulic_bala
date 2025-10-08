package com.balatro.community.entity;

import com.baomidou.mybatisplus.annotation.*;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * 评论实体类
 */
@TableName("comments")
@Data
public class Comment {
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    @TableField("post_id")
    private Long postId;
    
    @TableField("author_id")
    private Long authorId;
    
    @NotBlank(message = "评论内容不能为空")
    private String content;
    
    @TableField("parent_id")
    private Long parentId;
    
    @TableField("vote_score")
    private Integer voteScore = 0;
    
    @TableField(value = "created_at", fill = FieldFill.INSERT)
    private LocalDateTime createdAt;
    
    @TableField(value = "updated_at", fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;
    
    // 关联关系 - MyBatis-Plus中不需要在实体类中定义关联关系
    @TableField(exist = false)
    private Post post;
    
    @TableField(exist = false)
    private User author;
    
    @TableField(exist = false)
    private Comment parent;
    
    // 作者信息（用于查询结果映射）
    @TableField(exist = false)
    private String authorUsername;
    
    @TableField(exist = false)
    private String authorAvatarUrl;
    
    // 父评论信息（用于查询结果映射）
    @TableField(exist = false)
    private String parentAuthorUsername;
    
    @TableField(exist = false)
    private String parentContent;
    
    @TableField(exist = false)
    private List<Comment> replies = new ArrayList<>();
    
    @TableField(exist = false)
    private List<Vote> votes = new ArrayList<>();
    
    // 构造函数
    public Comment() {}
    
    public Comment(Long postId, Long authorId, String content) {
        this.postId = postId;
        this.authorId = authorId;
        this.content = content;
    }
    
    public Comment(Long postId, Long authorId, String content, Long parentId) {
        this.postId = postId;
        this.authorId = authorId;
        this.content = content;
        this.parentId = parentId;
    }
    
    
    @Override
    public String toString() {
        return "Comment{" +
                "id=" + id +
                ", post=" + (post != null ? post.getId() : null) +
                ", author=" + (author != null ? author.getUsername() : null) +
                ", parent=" + (parent != null ? parent.getId() : null) +
                ", voteScore=" + voteScore +
                ", createdAt=" + createdAt +
                '}';
    }
}


