package com.balatro.community.dto;

import com.balatro.community.entity.Comment;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 评论响应DTO
 */
@Data
public class CommentResponse {
    
    private Long id;
    private String content;
    private Integer voteScore;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    
    // 作者信息
    private Long authorId;
    private String authorUsername;
    private String authorAvatarUrl;
    
    // 父评论信息
    private Long parentId;
    private String parentAuthorUsername;
    private String parentContent;
    
    // 回复列表
    private List<CommentResponse> replies;
    
    // 构造函数
    public CommentResponse() {}
    
    public CommentResponse(Comment comment) {
        this.id = comment.getId();
        this.content = comment.getContent();
        this.voteScore = comment.getVoteScore();
        this.createdAt = comment.getCreatedAt();
        this.updatedAt = comment.getUpdatedAt();
        
        // 直接使用 authorId 字段
        this.authorId = comment.getAuthorId();
        
        // 优先使用查询结果中的作者信息，然后是author对象，最后是默认值
        if (comment.getAuthorUsername() != null) {
            this.authorUsername = comment.getAuthorUsername();
            this.authorAvatarUrl = comment.getAuthorAvatarUrl();
        } else if (comment.getAuthor() != null) {
            this.authorUsername = comment.getAuthor().getUsername();
            this.authorAvatarUrl = comment.getAuthor().getAvatarUrl();
        } else {
            // 设置默认值，避免显示为 null
            this.authorUsername = "用户" + comment.getAuthorId();
            this.authorAvatarUrl = null;
        }
        
        // 设置父评论信息
        if (comment.getParentId() != null) {
            this.parentId = comment.getParentId();
            // 优先使用查询结果中的父评论信息
            if (comment.getParentAuthorUsername() != null) {
                this.parentAuthorUsername = comment.getParentAuthorUsername();
            } else if (comment.getParent() != null && comment.getParent().getAuthor() != null) {
                this.parentAuthorUsername = comment.getParent().getAuthor().getUsername();
            } else {
                this.parentAuthorUsername = "用户" + comment.getParentId();
            }
            
            if (comment.getParentContent() != null) {
                this.parentContent = comment.getParentContent();
            } else if (comment.getParent() != null) {
                this.parentContent = comment.getParent().getContent();
            }
        }
        
        // 递归构建回复列表
        if (comment.getReplies() != null && !comment.getReplies().isEmpty()) {
            this.replies = comment.getReplies().stream()
                    .map(CommentResponse::new)
                    .collect(Collectors.toList());
        }
    }
    
}


