package com.balatro.community.dto;

import com.balatro.community.entity.Post;
import com.balatro.community.entity.PostImage;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 帖子响应DTO
 */
@Data
public class PostResponse implements Serializable {
    
    private Long id;
    private String title;
    private String content;
    private String category;
    private Integer voteScore;
    private Integer commentCount;
    private Integer viewCount;
    private Boolean isPinned;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    
    // 图片列表
    private List<String> images;
    
    // 作者信息
    private Long authorId;
    private String authorUsername;
    private String authorAvatarUrl;
    
    // 评论列表
    private List<CommentResponse> comments;
    
    
    // 构造函数
    public PostResponse() {}
    
    public PostResponse(Post post) {
        this.id = post.getId();
        this.title = post.getTitle();
        this.content = post.getContent();
        this.category = post.getCategory();
        this.voteScore = post.getVoteScore();
        this.commentCount = post.getCommentCount();
        this.viewCount = post.getViewCount();
        this.isPinned = post.getIsPinned();
        this.createdAt = post.getCreatedAt();
        this.updatedAt = post.getUpdatedAt();
        
        // 处理图片
        if (post.getImages() != null && !post.getImages().isEmpty()) {
            this.images = post.getImages().stream()
                    .map(PostImage::getImageUrl)
                    .toList();
        }
        
        if (post.getAuthor() != null) {
            this.authorId = post.getAuthor().getId();
            this.authorUsername = post.getAuthor().getUsername();
            this.authorAvatarUrl = post.getAuthor().getAvatarUrl();
        }
    }
    
}


