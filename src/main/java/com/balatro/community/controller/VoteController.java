package com.balatro.community.controller;

import com.balatro.community.annotation.LoginRequired;
import com.balatro.community.dto.VoteRequest;
import com.balatro.community.dto.VoteResponse;
import com.balatro.community.entity.User;
import com.balatro.community.entity.Vote;
import com.balatro.community.service.UserService;
import com.balatro.community.service.VoteService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 投票控制器
 */
@RestController
@RequestMapping("/api/votes")
@CrossOrigin(origins = "*")
public class VoteController {
    
    @Autowired
    private VoteService voteService;
    
    @Autowired
    private UserService userService;
    
    /**
     * 对帖子投票
     */
    @PostMapping("/posts/{postId}")
    @LoginRequired(description = "投票需要登录")
    public ResponseEntity<?> votePost(@PathVariable Long postId,
                                    @Valid @RequestBody VoteRequest voteRequest,
                                    HttpServletRequest request) {
        try {
            Long userId = (Long) request.getAttribute("userId");
            User user = userService.findById(userId);
            if (user == null) {
                throw new RuntimeException("用户不存在");
            }
            
            Vote vote = voteService.votePost(postId, user.getId(), voteRequest.getVoteType());
            
            if (vote == null) {
                Map<String, String> result = new HashMap<>();
                result.put("message", "投票已取消");
                return ResponseEntity.ok(result);
            }
            
            VoteResponse response = new VoteResponse(vote);
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
    
    /**
     * 对评论投票
     */
    @PostMapping("/comments/{commentId}")
    @LoginRequired(description = "投票需要登录")
    public ResponseEntity<?> voteComment(@PathVariable Long commentId,
                                       @Valid @RequestBody VoteRequest voteRequest,
                                       HttpServletRequest request) {
        try {
            Long userId = (Long) request.getAttribute("userId");
            User user = userService.findById(userId);
            if (user == null) {
                throw new RuntimeException("用户不存在");
            }
            
            Vote vote = voteService.voteComment(commentId, user.getId(), voteRequest.getVoteType());
            
            if (vote == null) {
                Map<String, String> result = new HashMap<>();
                result.put("message", "投票已取消");
                return ResponseEntity.ok(result);
            }
            
            VoteResponse response = new VoteResponse(vote);
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
    
    /**
     * 获取用户对帖子的投票状态
     */
    @GetMapping("/posts/{postId}/user-vote")
    @LoginRequired(description = "获取投票状态需要登录")
    public ResponseEntity<?> getUserVoteForPost(@PathVariable Long postId, HttpServletRequest request) {
        try {
            Long userId = (Long) request.getAttribute("userId");
            User user = userService.findById(userId);
            if (user == null) {
                throw new RuntimeException("用户不存在");
            }
            
            Integer voteType = voteService.getVoteTypeForPost(user.getId(), postId);
            
            if (voteType != 0) {
                Map<String, Object> result = new HashMap<>();
                result.put("voted", true);
                result.put("voteType", voteType);
                return ResponseEntity.ok(result);
            } else {
                Map<String, Object> result = new HashMap<>();
                result.put("voted", false);
                result.put("voteType", null);
                return ResponseEntity.ok(result);
            }
            
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
    
    /**
     * 获取用户对评论的投票状态
     */
    @GetMapping("/comments/{commentId}/user-vote")
    @LoginRequired(description = "获取投票状态需要登录")
    public ResponseEntity<?> getUserVoteForComment(@PathVariable Long commentId, HttpServletRequest request) {
        try {
            Long userId = (Long) request.getAttribute("userId");
            User user = userService.findById(userId);
            if (user == null) {
                throw new RuntimeException("用户不存在");
            }
            
            Integer voteType = voteService.getVoteTypeForComment(user.getId(), commentId);
            
            if (voteType != 0) {
                Map<String, Object> result = new HashMap<>();
                result.put("voted", true);
                result.put("voteType", voteType);
                return ResponseEntity.ok(result);
            } else {
                Map<String, Object> result = new HashMap<>();
                result.put("voted", false);
                result.put("voteType", null);
                return ResponseEntity.ok(result);
            }
            
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
    
    /**
     * 获取帖子的投票统计
     */
    @GetMapping("/posts/{postId}/stats")
    public ResponseEntity<?> getPostVoteStats(@PathVariable Long postId) {
        try {
            long upvotes = voteService.countUpvotesByPost(postId);
            long downvotes = voteService.countDownvotesByPost(postId);
            
            Map<String, Object> stats = new HashMap<>();
            stats.put("upvotes", upvotes);
            stats.put("downvotes", downvotes);
            stats.put("total", upvotes + downvotes);
            stats.put("score", upvotes - downvotes);
            
            return ResponseEntity.ok(stats);
            
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
    
    /**
     * 获取评论的投票统计
     */
    @GetMapping("/comments/{commentId}/stats")
    public ResponseEntity<?> getCommentVoteStats(@PathVariable Long commentId) {
        try {
            long upvotes = voteService.countUpvotesByComment(commentId);
            long downvotes = voteService.countDownvotesByComment(commentId);
            
            Map<String, Object> stats = new HashMap<>();
            stats.put("upvotes", upvotes);
            stats.put("downvotes", downvotes);
            stats.put("total", upvotes + downvotes);
            stats.put("score", upvotes - downvotes);
            
            return ResponseEntity.ok(stats);
            
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
    
    /**
     * 获取帖子的所有投票
     */
    @GetMapping("/posts/{postId}")
    public ResponseEntity<?> getVotesByPost(@PathVariable Long postId) {
        try {
            List<Vote> votes = voteService.getVotesByPost(postId);
            List<VoteResponse> responses = votes.stream()
                    .map(VoteResponse::new)
                    .collect(Collectors.toList());
            
            return ResponseEntity.ok(responses);
            
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
    
    /**
     * 获取评论的所有投票
     */
    @GetMapping("/comments/{commentId}")
    public ResponseEntity<?> getVotesByComment(@PathVariable Long commentId) {
        try {
            List<Vote> votes = voteService.getVotesByComment(commentId);
            List<VoteResponse> responses = votes.stream()
                    .map(VoteResponse::new)
                    .collect(Collectors.toList());
            
            return ResponseEntity.ok(responses);
            
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
    
    /**
     * 取消对帖子的投票
     */
    @DeleteMapping("/posts/{postId}")
    @LoginRequired(description = "取消投票需要登录")
    public ResponseEntity<?> removeVoteFromPost(@PathVariable Long postId, HttpServletRequest request) {
        try {
            Long userId = (Long) request.getAttribute("userId");
            User user = userService.findById(userId);
            if (user == null) {
                throw new RuntimeException("用户不存在");
            }
            
            voteService.removeVoteFromPost(user.getId(), postId);
            
            Map<String, String> result = new HashMap<>();
            result.put("message", "投票已取消");
            return ResponseEntity.ok(result);
            
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
    
    /**
     * 取消对评论的投票
     */
    @DeleteMapping("/comments/{commentId}")
    @LoginRequired(description = "取消投票需要登录")
    public ResponseEntity<?> removeVoteFromComment(@PathVariable Long commentId, HttpServletRequest request) {
        try {
            Long userId = (Long) request.getAttribute("userId");
            User user = userService.findById(userId);
            if (user == null) {
                throw new RuntimeException("用户不存在");
            }
            
            voteService.removeVoteFromComment(user.getId(), commentId);
            
            Map<String, String> result = new HashMap<>();
            result.put("message", "投票已取消");
            return ResponseEntity.ok(result);
            
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
}


