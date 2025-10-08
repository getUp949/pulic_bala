package com.balatro.community.dto;

import com.balatro.community.entity.Vote;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 投票响应DTO
 */
@Data
public class VoteResponse {
    
    private Long id;
    private Integer voteType;
    private LocalDateTime createdAt;
    
    // 用户信息
    private Long userId;
    private String username;
    
    // 投票目标信息
    private Long postId;
    private Long commentId;
    
    // 构造函数
    public VoteResponse() {}
    
    public VoteResponse(Vote vote) {
        this.id = vote.getId();
        this.voteType = vote.getVoteType();
        this.createdAt = vote.getCreatedAt();
        
        if (vote.getUser() != null) {
            this.userId = vote.getUser().getId();
            this.username = vote.getUser().getUsername();
        }
        
        if (vote.getPost() != null) {
            this.postId = vote.getPost().getId();
        }
        
        if (vote.getComment() != null) {
            this.commentId = vote.getComment().getId();
        }
    }
    
}


