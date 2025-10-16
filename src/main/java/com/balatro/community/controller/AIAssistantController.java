package com.balatro.community.controller;

import com.balatro.community.annotation.LoginRequired;
import com.balatro.community.dto.AIChatRequest;
import com.balatro.community.dto.AIChatResponse;
import com.balatro.community.entity.AIChatMessage;
import com.balatro.community.entity.AIChatSession;
import com.balatro.community.service.AiAssistantService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpServletRequest;
import java.util.*;

/**
 * AI助手控制器
 */
@RestController
@RequestMapping("/api/ai")
@CrossOrigin(origins = "*")
public class AIAssistantController {
    
    @Autowired
    private AiAssistantService aiAssistantService;
    
    /**
     * 发送消息给AI助手
     */
    @PostMapping("/chat")
    public ResponseEntity<?> sendMessage(@RequestBody AIChatRequest request, HttpServletRequest httpRequest) {
        try {
            // 从JWT token中获取用户ID
            Long userId = getCurrentUserId(httpRequest);
            AIChatResponse response = aiAssistantService.processChatRequest(request, userId);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", "处理消息失败: " + e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
    
    /**
     * 获取AI助手状态
     */
    @GetMapping("/status")
    public ResponseEntity<?> getStatus() {
        try {
            Map<String, Object> status = new HashMap<>();
            status.put("status", "online");
            status.put("message", "AI助手正在运行");
            status.put("timestamp", System.currentTimeMillis());
            return ResponseEntity.ok(status);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", "获取状态失败: " + e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
    
    /**
     * 获取聊天历史
     */
    @GetMapping("/chat/history/{sessionId}")
    @LoginRequired(description = "获取聊天历史需要登录")
    public ResponseEntity<?> getChatHistory(@PathVariable String sessionId) {
        try {
            List<AIChatMessage> messages = aiAssistantService.getSessionMessages(sessionId);
            return ResponseEntity.ok(messages);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", "获取聊天历史失败: " + e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
    
    /**
     * 获取用户聊天会话列表
     */
    @GetMapping("/chat/sessions")
    @LoginRequired(description = "获取聊天会话需要登录")
    public ResponseEntity<?> getUserChatSessions(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size,
            HttpServletRequest httpRequest) {
        try {
            Long userId = getCurrentUserId(httpRequest);
            Page<AIChatSession> pageParam = new Page<>(page, size);
            IPage<AIChatSession> sessions = aiAssistantService.getUserChatHistory(userId, pageParam);
            return ResponseEntity.ok(sessions);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", "获取聊天会话失败: " + e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
    
    /**
     * 删除聊天会话
     */
    @DeleteMapping("/chat/history/{sessionId}")
    @LoginRequired(description = "删除聊天会话需要登录")
    public ResponseEntity<?> deleteChatSession(@PathVariable String sessionId, HttpServletRequest httpRequest) {
        try {
            Long userId = getCurrentUserId(httpRequest);
            aiAssistantService.deleteSession(sessionId, userId);
            
            Map<String, String> result = new HashMap<>();
            result.put("message", "聊天会话已删除");
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", "删除聊天会话失败: " + e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
    
    /**
     * 获取AI助手建议
     */
    @PostMapping("/suggestions")
    public ResponseEntity<?> getSuggestions(@RequestBody Map<String, String> request) {
        try {
            String context = request.get("context");
            
            Map<String, Object> suggestions = new HashMap<>();
            suggestions.put("context", context);
            suggestions.put("suggestions", generateContextualSuggestions(context));
            suggestions.put("timestamp", System.currentTimeMillis());
            
            return ResponseEntity.ok(suggestions);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", "获取建议失败: " + e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
    
    /**
     * 分析卡牌组合
     */
    @PostMapping("/analyze/cards")
    public ResponseEntity<?> analyzeCardCombination(@RequestBody Map<String, Object> request) {
        try {
            @SuppressWarnings("unchecked")
            List<String> cards = (List<String>) request.get("cards");
            String gameState = (String) request.get("gameState");
            
            // 使用AI服务分析卡牌
            String analysis = aiAssistantService.analyzeCardCombination(cards, gameState);
            
            Map<String, Object> result = new HashMap<>();
            result.put("cards", cards);
            result.put("gameState", gameState);
            result.put("analysis", analysis);
            result.put("timestamp", System.currentTimeMillis());
            
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", "分析卡牌组合失败: " + e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
    
    /**
     * 获取游戏策略建议
     */
    @PostMapping("/strategy")
    public ResponseEntity<?> getStrategyAdvice(@RequestBody Map<String, Object> request) {
        try {
            String gameState = (String) request.get("gameState");
            String difficulty = (String) request.get("difficulty");
            String playerLevel = (String) request.get("playerLevel");
            
            // 使用AI服务生成策略建议
            String advice = aiAssistantService.generateStrategyAdvice(gameState, difficulty, playerLevel);
            
            Map<String, Object> strategy = new HashMap<>();
            strategy.put("gameState", gameState);
            strategy.put("difficulty", difficulty);
            strategy.put("playerLevel", playerLevel);
            strategy.put("advice", advice);
            strategy.put("timestamp", System.currentTimeMillis());
            
            return ResponseEntity.ok(strategy);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", "获取策略建议失败: " + e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
    
    /**
     * 获取AI助手统计信息
     */
    @GetMapping("/statistics")
    @LoginRequired(admin = true, description = "获取AI助手统计信息需要管理员权限")
    public ResponseEntity<?> getAIStatistics() {
        try {
            Map<String, Object> statistics = aiAssistantService.getAIStatistics();
            return ResponseEntity.ok(statistics);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", "获取统计信息失败: " + e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
    
    /**
     * 获取新手指导
     */
    @PostMapping("/guide/newbie")
    public ResponseEntity<?> getNewbieGuide(@RequestBody Map<String, String> request) {
        try {
            String question = request.get("question");
            String guide = aiAssistantService.generateNewbieGuide(question);
            
            Map<String, Object> result = new HashMap<>();
            result.put("question", question);
            result.put("guide", guide);
            result.put("timestamp", System.currentTimeMillis());
            
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", "获取新手指导失败: " + e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
    
    /**
     * 获取得分技巧
     */
    @PostMapping("/tips/scoring")
    public ResponseEntity<?> getScoringTips(@RequestBody Map<String, String> request) {
        try {
            String situation = request.get("situation");
            String tips = aiAssistantService.generateScoringTips(situation);
            
            Map<String, Object> result = new HashMap<>();
            result.put("situation", situation);
            result.put("tips", tips);
            result.put("timestamp", System.currentTimeMillis());
            
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", "获取得分技巧失败: " + e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
    
    /**
     * 生成上下文相关的建议
     */
    private String[] generateContextualSuggestions(String context) {
        List<String> suggestions = new ArrayList<>();
        
        if (context == null || context.isEmpty()) {
            suggestions.addAll(Arrays.asList(
                "推荐一些新手卡牌组合",
                "如何提高得分？",
                "解释一下小丑牌规则",
                "分析我的卡牌组合"
            ));
        } else if (context.contains("新手") || context.contains("入门")) {
            suggestions.addAll(Arrays.asList(
                "推荐一些新手卡牌组合",
                "解释基本游戏规则",
                "如何快速上手游戏",
                "新手常见问题解答"
            ));
        } else if (context.contains("得分") || context.contains("高分")) {
            suggestions.addAll(Arrays.asList(
                "提高得分的技巧",
                "卡牌组合策略",
                "风险控制方法",
                "高分策略分享"
            ));
        } else if (context.contains("卡牌") || context.contains("组合")) {
            suggestions.addAll(Arrays.asList(
                "分析我的卡牌组合",
                "推荐强力卡牌组合",
                "卡牌效果详解",
                "组合使用技巧"
            ));
        } else {
            suggestions.addAll(Arrays.asList(
                "推荐一些新手卡牌组合",
                "如何提高得分？",
                "解释一下小丑牌规则",
                "分析我的卡牌组合"
            ));
        }
        
        return suggestions.toArray(new String[0]);
    }
    
    /**
     * 获取当前用户ID（从JWT token中解析）
     * 从HttpServletRequest中获取由AuthInterceptor设置的userId属性
     */
    private Long getCurrentUserId(HttpServletRequest request) {
        // 从请求属性中获取用户ID，由AuthInterceptor在验证JWT token后设置
        Object userIdObj = request.getAttribute("userId");
        if (userIdObj instanceof Long) {
            return (Long) userIdObj;
        }
        // 如果没有找到用户ID，返回null表示匿名用户
        return null;
    }
    
}