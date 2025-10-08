package com.balatro.community.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 投票请求DTO
 */
@Data
public class VoteRequest {
    
    @NotNull(message = "投票类型不能为空")
    private Integer voteType; // 1: 点赞, -1: 点踩
    
    private Long postId; // 帖子ID（可选）
    private Long commentId; // 评论ID（可选）
    
    // 构造函数
    public VoteRequest() {}
    
    public VoteRequest(Integer voteType, Long postId, Long commentId) {
        this.voteType = voteType;
        this.postId = postId;
        this.commentId = commentId;
    }
    
}


