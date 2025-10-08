package com.balatro.community.entity;

import com.baomidou.mybatisplus.annotation.*;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 投票实体类
 */
@TableName("votes")
@Data
public class Vote {
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    @TableField("user_id")
    private Long userId;
    
    @TableField("post_id")
    private Long postId;
    
    @TableField("comment_id")
    private Long commentId;
    
    @NotNull(message = "投票类型不能为空")
    @TableField("vote_type")
    private Integer voteType; // 1: 点赞, -1: 点踩
    
    @TableField(value = "created_at", fill = FieldFill.INSERT)
    private LocalDateTime createdAt;
    
    @TableField(value = "updated_at", fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;
    
    // 关联关系 - MyBatis-Plus中不需要在实体类中定义关联关系
    @TableField(exist = false)
    private User user;
    
    @TableField(exist = false)
    private Post post;
    
    @TableField(exist = false)
    private Comment comment;
    
    // 构造函数
    public Vote() {}
    
    public Vote(Long userId, Long postId, Integer voteType) {
        this.userId = userId;
        this.postId = postId;
        this.voteType = voteType;
    }
    
    public Vote(Long userId, Long commentId, Integer voteType, boolean isComment) {
        this.userId = userId;
        this.commentId = commentId;
        this.voteType = voteType;
    }
    
    
    @Override
    public String toString() {
        return "Vote{" +
                "id=" + id +
                ", user=" + (user != null ? user.getUsername() : null) +
                ", post=" + (post != null ? post.getId() : null) +
                ", comment=" + (comment != null ? comment.getId() : null) +
                ", voteType=" + voteType +
                ", createdAt=" + createdAt +
                '}';
    }
}


