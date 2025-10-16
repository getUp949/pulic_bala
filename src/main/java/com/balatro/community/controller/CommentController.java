package com.balatro.community.controller;

import com.balatro.community.annotation.LoginRequired;
import com.balatro.community.dto.CommentRequest;
import com.balatro.community.dto.CommentResponse;
import com.balatro.community.entity.Comment;
import com.balatro.community.entity.User;
import com.balatro.community.service.CommentService;
import com.balatro.community.service.UserService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.springframework.http.ResponseEntity;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 评论控制器
 */
@RestController
@RequestMapping("/api/comments")
@CrossOrigin(origins = "*")
public class CommentController {
    
    @Autowired
    private CommentService commentService;
    
    @Autowired
    private UserService userService;
    
    /**
     * 创建评论
     */
    @PostMapping("/posts/{postId}")
    @LoginRequired(description = "创建评论需要登录")
    public ResponseEntity<?> createComment(@PathVariable Long postId,
                                         @Valid @RequestBody CommentRequest commentRequest,
                                         HttpServletRequest request) {
        try {
            Long userId = (Long) request.getAttribute("userId");
            User user = userService.findById(userId);
            if (user == null) {
                throw new RuntimeException("用户不存在");
            }
            
            Comment comment = commentService.createComment(
                postId,
                commentRequest.getContent(),
                user.getId(),
                commentRequest.getParentId()
            );
            
            CommentResponse response = new CommentResponse(comment);
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
    
    /**
     * 获取帖子评论
     */
    @GetMapping("/posts/{postId}")
    public ResponseEntity<?> getCommentsByPost(@PathVariable Long postId,
                                             @RequestParam(defaultValue = "0") int page,
                                             @RequestParam(defaultValue = "20") int size) {
        try {
            Page<Comment> comments = commentService.getCommentsByPost(postId, page, size);
            List<CommentResponse> responses = comments.getRecords().stream()
                    .map(CommentResponse::new)
                    .collect(Collectors.toList());
            
            Map<String, Object> result = new HashMap<>();
            result.put("content", responses);
            result.put("totalElements", comments.getTotal());

            result.put("totalPages", comments.getPages());
            result.put("currentPage", comments.getCurrent());
            result.put("size", comments.getSize());
            
            return ResponseEntity.ok(result);
            
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
    
    /**
     * 获取评论详情
     */
    @GetMapping("/{id}")
    public ResponseEntity<?> getComment(@PathVariable Long id) {
        try {
            Comment comment = commentService.getCommentById(id);
            if (comment == null) {
                throw new RuntimeException("评论不存在");
            }
            
            CommentResponse response = new CommentResponse(comment);
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
    
    /**
     * 更新评论
     */
    @PutMapping("/{id}")
    @LoginRequired(description = "更新评论需要登录")
    public ResponseEntity<?> updateComment(@PathVariable Long id,
                                         @Valid @RequestBody CommentRequest commentRequest,
                                         HttpServletRequest request) {
        try {
            Long userId = (Long) request.getAttribute("userId");
            User user = userService.findById(userId);
            if (user == null) {
                throw new RuntimeException("用户不存在");
            }
            
            Comment comment = commentService.getCommentById(id);
            if (comment == null) {
                throw new RuntimeException("评论不存在");
            }
            
            // 检查权限
            if (!comment.getAuthorId().equals(user.getId())) {
                Map<String, String> error = new HashMap<>();
                error.put("error", "无权限修改此评论");
                return ResponseEntity.badRequest().body(error);
            }
            
            Comment updatedComment = commentService.updateComment(id, commentRequest.getContent());
            CommentResponse response = new CommentResponse(updatedComment);
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
    
    /**
     * 删除评论
     */
    @DeleteMapping("/{id}")
    @LoginRequired(description = "删除评论需要登录")
    public ResponseEntity<?> deleteComment(@PathVariable Long id, HttpServletRequest request) {
        try {
            Long userId = (Long) request.getAttribute("userId");
            User user = userService.findById(userId);
            if (user == null) {
                throw new RuntimeException("用户不存在");
            }
            
            Comment comment = commentService.getCommentById(id);
            if (comment == null) {
                throw new RuntimeException("评论不存在");
            }
            
            // 检查权限
            if (!comment.getAuthorId().equals(user.getId())) {
                Map<String, String> error = new HashMap<>();
                error.put("error", "无权限删除此评论");
                return ResponseEntity.badRequest().body(error);
            }
            
            commentService.deleteComment(id);
            Map<String, String> success = new HashMap<>();
            success.put("message", "评论删除成功");
            return ResponseEntity.ok(success);
            
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
    
    /**
     * 获取评论回复
     */
    @GetMapping("/{id}/replies")
    public ResponseEntity<?> getCommentReplies(@PathVariable Long id) {
        try {
            List<Comment> replies = commentService.getRepliesByParent(id);
            List<CommentResponse> responses = replies.stream()
                    .map(CommentResponse::new)
                    .collect(Collectors.toList());
            
            return ResponseEntity.ok(responses);
            
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
    
    /**
     * 搜索评论
     */
    @GetMapping("/search")
    public ResponseEntity<?> searchComments(@RequestParam String keyword,
                                          @RequestParam(defaultValue = "0") int page,
                                          @RequestParam(defaultValue = "20") int size) {
        try {
            Page<Comment> comments = commentService.searchComments(keyword, page, size);
            List<CommentResponse> responses = comments.getRecords().stream()
                    .map(CommentResponse::new)
                    .collect(Collectors.toList());
            
            Map<String, Object> result = new HashMap<>();
            result.put("content", responses);
            result.put("totalElements", comments.getTotal());
            result.put("totalPages", comments.getPages());
            result.put("currentPage", comments.getCurrent());
            result.put("size", comments.getSize());
            
            return ResponseEntity.ok(result);
            
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
    
    /**
     * 获取热门评论
     */
    @GetMapping("/popular")
    public ResponseEntity<?> getPopularComments(@RequestParam(defaultValue = "0") int page,
                                              @RequestParam(defaultValue = "20") int size) {
        try {
            Page<Comment> comments = commentService.getPopularComments(0, page, size);
            List<CommentResponse> responses = comments.getRecords().stream()
                    .map(CommentResponse::new)
                    .collect(Collectors.toList());
            
            Map<String, Object> result = new HashMap<>();
            result.put("content", responses);
            result.put("totalElements", comments.getTotal());
            result.put("totalPages", comments.getPages());
            result.put("currentPage", comments.getCurrent());
            result.put("size", comments.getSize());
            
            return ResponseEntity.ok(result);
            
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
}


