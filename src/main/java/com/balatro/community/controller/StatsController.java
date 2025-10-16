package com.balatro.community.controller;

import com.balatro.community.service.StatsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * 社区统计控制器
 */
@RestController
@RequestMapping("/api/stats")
@CrossOrigin(origins = "*")
public class StatsController {

    @Autowired
    private StatsService statsService;

    /**
     * 获取社区统计信息
     */
    @GetMapping("/community")
    public ResponseEntity<Map<String, Object>> getCommunityStats() {
        try {
            Map<String, Object> stats = statsService.getCommunityStats();
            return ResponseEntity.ok(stats);
        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", "获取社区统计失败: " + e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    /**
     * 获取帖子统计信息
     */
    @GetMapping("/posts")
    public ResponseEntity<Map<String, Object>> getPostStats() {
        try {
            Map<String, Object> stats = statsService.getPostStats();
            return ResponseEntity.ok(stats);
        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", "获取帖子统计失败: " + e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    /**
     * 获取用户统计信息
     */
    @GetMapping("/users")
    public ResponseEntity<Map<String, Object>> getUserStats() {
        try {
            Map<String, Object> stats = statsService.getUserStats();
            return ResponseEntity.ok(stats);
        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", "获取用户统计失败: " + e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    /**
     * 获取评论统计信息
     */
    @GetMapping("/comments")
    public ResponseEntity<Map<String, Object>> getCommentStats() {
        try {
            Map<String, Object> stats = statsService.getCommentStats();
            return ResponseEntity.ok(stats);
        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", "获取评论统计失败: " + e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    /**
     * 获取投票统计信息
     */
    @GetMapping("/votes")
    public ResponseEntity<Map<String, Object>> getVoteStats() {
        try {
            Map<String, Object> stats = statsService.getVoteStats();
            return ResponseEntity.ok(stats);
        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", "获取投票统计失败: " + e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
}





