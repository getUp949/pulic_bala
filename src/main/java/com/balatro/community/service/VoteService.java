package com.balatro.community.service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.balatro.community.entity.Comment;
import com.balatro.community.entity.Post;
import com.balatro.community.entity.User;
import com.balatro.community.entity.Vote;
import com.balatro.community.mapper.VoteMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 投票服务类
 */
@Service
@Transactional
public class VoteService extends ServiceImpl<VoteMapper, Vote> {
    
    @Autowired
    private PostService postService;
    
    @Autowired
    private CommentService commentService;
    
    @Autowired
    private UserService userService;
    
    @Autowired
    private PostCacheService postCacheService;
    
    /**
     * 对帖子投票
     */
    public Vote votePost(Long postId, Long userId, Integer voteType) {
        Post post = postService.getById(postId);
        if (post == null) {
            throw new RuntimeException("帖子不存在");
        }
        
        User user = userService.findById(userId);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }
        
        // 检查是否已经投过票
        Vote existingVote = baseMapper.findByUserAndPost(userId, postId);
        
        if (existingVote != null) {
            // 如果投票类型相同，则取消投票
            if (existingVote.getVoteType().equals(voteType)) {
                removeById(existingVote.getId());
                postCacheService.evictAllCaches();
                return null;
            } else {
                // 如果投票类型不同，则更新投票
                existingVote.setVoteType(voteType);
                updateById(existingVote);
                postCacheService.evictAllCaches();
                return existingVote;
            }
        } else {
            // 创建新投票
            Vote vote = new Vote(userId, postId, voteType);
            save(vote);
            postCacheService.evictAllCaches();
            return vote;
        }
    }
    
    /**
     * 对评论投票
     */
    public Vote voteComment(Long commentId, Long userId, Integer voteType) {
        Comment comment = commentService.getById(commentId);
        if (comment == null) {
            throw new RuntimeException("评论不存在");
        }
        
        User user = userService.findById(userId);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }
        
        // 检查是否已经投过票
        Vote existingVote = baseMapper.findByUserAndComment(userId, commentId);
        
        if (existingVote != null) {
            // 如果投票类型相同，则取消投票
            if (existingVote.getVoteType().equals(voteType)) {
                removeById(existingVote.getId());
                postCacheService.evictAllCaches();
                return null;
            } else {
                // 如果投票类型不同，则更新投票
                existingVote.setVoteType(voteType);
                updateById(existingVote);
                postCacheService.evictAllCaches();
                return existingVote;
            }
        } else {
            // 创建新投票
            Vote vote = new Vote(userId, commentId, voteType, true);
            save(vote);
            postCacheService.evictAllCaches();
            return vote;
        }
    }
    
    /**
     * 获取帖子的投票
     */
    @Cacheable(value = "votes", key = "'post-' + #postId")
    public List<Vote> getVotesByPost(Long postId) {
        return baseMapper.findByPost(postId);
    }
    
    /**
     * 获取评论的投票
     */
    @Cacheable(value = "votes", key = "'comment-' + #commentId")
    public List<Vote> getVotesByComment(Long commentId) {
        return baseMapper.findByComment(commentId);
    }
    
    /**
     * 获取用户的投票
     */
    @Cacheable(value = "votes", key = "'user-' + #userId")
    public List<Vote> getVotesByUser(Long userId) {
        return baseMapper.findByUser(userId);
    }
    
    /**
     * 检查用户是否对帖子投过票
     */
    public boolean hasVotedPost(Long userId, Long postId) {
        return baseMapper.existsByUserAndPost(userId, postId);
    }
    
    /**
     * 检查用户是否对评论投过票
     */
    public boolean hasVotedComment(Long userId, Long commentId) {
        return baseMapper.existsByUserAndComment(userId, commentId);
    }
    
    /**
     * 获取用户对帖子的投票类型
     */
    public Integer getVoteTypeForPost(Long userId, Long postId) {
        Vote vote = baseMapper.findByUserAndPost(userId, postId);
        return vote != null ? vote.getVoteType() : 0;
    }
    
    /**
     * 获取用户对评论的投票类型
     */
    public Integer getVoteTypeForComment(Long userId, Long commentId) {
        Vote vote = baseMapper.findByUserAndComment(userId, commentId);
        return vote != null ? vote.getVoteType() : 0;
    }
    
    /**
     * 统计帖子的点赞数量
     */
    public long countUpvotesByPost(Long postId) {
        return baseMapper.countUpvotesByPost(postId);
    }
    
    /**
     * 统计帖子的点踩数量
     */
    public long countDownvotesByPost(Long postId) {
        return baseMapper.countDownvotesByPost(postId);
    }
    
    /**
     * 统计评论的点赞数量
     */
    public long countUpvotesByComment(Long commentId) {
        return baseMapper.countUpvotesByComment(commentId);
    }
    
    /**
     * 统计评论的点踩数量
     */
    public long countDownvotesByComment(Long commentId) {
        return baseMapper.countDownvotesByComment(commentId);
    }
    
    /**
     * 删除用户对帖子的投票
     */
    @CacheEvict(value = {"posts", "votes"}, key = "#postId")
    public void removeVoteFromPost(Long userId, Long postId) {
        Vote vote = baseMapper.findByUserAndPost(userId, postId);
        if (vote != null) {
            removeById(vote.getId());
        }
    }
    
    /**
     * 删除用户对评论的投票
     */
    @CacheEvict(value = {"comments", "votes"}, key = "#commentId")
    public void removeVoteFromComment(Long userId, Long commentId) {
        Vote vote = baseMapper.findByUserAndComment(userId, commentId);
        if (vote != null) {
            removeById(vote.getId());
        }
    }
}
