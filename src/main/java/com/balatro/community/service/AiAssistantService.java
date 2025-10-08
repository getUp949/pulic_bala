package com.balatro.community.service;

import com.balatro.community.dto.AIChatRequest;
import com.balatro.community.dto.AIChatResponse;
import com.balatro.community.entity.AIChatMessage;
import com.balatro.community.entity.AIChatSession;
import com.balatro.community.repository.AIChatMessageRepository;
import com.balatro.community.repository.AIChatSessionRepository;
import com.balatro.community.mapper.UserMapper;
import dev.langchain4j.data.message.ChatMessage;
import dev.langchain4j.data.message.UserMessage;
import dev.langchain4j.data.message.AiMessage;
import org.springframework.beans.factory.annotation.Autowired;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * AI助手服务类
 * 使用LangChain4j提供智能AI功能
 */
@Service
@Transactional
public class AiAssistantService {
    
    @Autowired
    private AIChatSessionRepository sessionRepository;
    
    @Autowired
    private AIChatMessageRepository messageRepository;
    
    @Autowired
    private UserMapper userMapper;
    
    @Autowired
    private AIModelService aiModelService;
    
    @Autowired
    private RAGService ragService;
    
    /**
     * 处理AI聊天请求
     */
    public AIChatResponse processChatRequest(AIChatRequest request, Long userId) {
        long startTime = System.currentTimeMillis();
        
        try {
            // 获取或创建会话
            AIChatSession session = getOrCreateSession(request.getSessionId(), userId);
            
            // 保存用户消息
            AIChatMessage userMessage = new AIChatMessage(session.getId(), AIChatMessage.SENDER_USER, request.getMessage());
            messageRepository.insert(userMessage);
            
            // 获取会话历史
            List<AIChatMessage> sessionMessages = messageRepository.findBySessionId(session.getId());
            List<ChatMessage> chatHistory = convertToChatMessages(sessionMessages);
            
            // 使用RAG增强的AI模型生成回复
            String aiResponse = ragService.generateRAGResponse(request.getMessage(), chatHistory);
            
            // 保存AI消息
            AIChatMessage aiMessage = new AIChatMessage(session.getId(), AIChatMessage.SENDER_AI, aiResponse);
            aiMessage.setTokensUsed(aiModelService.estimateTokens(aiResponse));
            aiMessage.setResponseTimeMs(System.currentTimeMillis() - startTime);
            messageRepository.insert(aiMessage);
            
            // 更新会话
            session.setUpdatedAt(LocalDateTime.now());
            sessionRepository.updateById(session);
            
            // 构建响应
            AIChatResponse response = new AIChatResponse(aiResponse, session.getSessionId());
            response.setMessageId(aiMessage.getId().toString());
            response.setTokensUsed(aiMessage.getTokensUsed());
            response.setResponseTimeMs(aiMessage.getResponseTimeMs());
            response.setSuggestions(generateSuggestions(request.getMessage()));
            
            return response;
            
        } catch (Exception e) {
            // 记录错误并返回默认回复
            System.err.println("处理AI聊天请求时出错: " + e.getMessage());
            e.printStackTrace();
            return new AIChatResponse("抱歉，我遇到了一些技术问题，请稍后再试。", request.getSessionId());
        }
    }
    
    /**
     * 获取或创建会话
     */
    private AIChatSession getOrCreateSession(String sessionId, Long userId) {
        AIChatSession existingSession = sessionRepository.findBySessionId(sessionId);
        
        if (existingSession != null) {
            return existingSession;
        }
        
        // 创建新会话
        AIChatSession session = new AIChatSession(sessionId, userId);
        
        // 生成会话标题
        session.setTitle("AI助手对话 - " + LocalDateTime.now().toLocalDate());
        
        sessionRepository.insert(session);
        return session;
    }
    
    /**
     * 将数据库消息转换为LangChain4j聊天消息
     */
    private List<ChatMessage> convertToChatMessages(List<AIChatMessage> messages) {
        return messages.stream()
                .map(msg -> {
                    if (AIChatMessage.SENDER_USER.equals(msg.getSenderType())) {
                        return UserMessage.from(msg.getContent());
                    } else {
                        return AiMessage.from(msg.getContent());
                    }
                })
                .collect(Collectors.toList());
    }
    
    /**
     * 分析卡牌组合
     */
    public String analyzeCardCombination(List<String> cards, String gameState) {
        return aiModelService.analyzeCards(cards, gameState);
    }
    
    /**
     * 生成策略建议
     */
    public String generateStrategyAdvice(String gameState, String difficulty, String playerLevel) {
        return aiModelService.generateStrategyAdvice(gameState, difficulty, playerLevel);
    }
    
    /**
     * 生成新手指导
     */
    public String generateNewbieGuide(String specificQuestion) {
        return aiModelService.generateNewbieGuide(specificQuestion);
    }
    
    /**
     * 生成得分技巧
     */
    public String generateScoringTips(String currentSituation) {
        return aiModelService.generateScoringTips(currentSituation);
    }
    
    /**
     * 生成建议
     */
    private String[] generateSuggestions(String message) {
        List<String> suggestions = new ArrayList<>();
        
        if (message.contains("新手") || message.contains("入门")) {
            suggestions.addAll(Arrays.asList(
                "推荐一些新手卡牌组合",
                "解释基本游戏规则",
                "如何快速上手游戏",
                "新手常见问题解答"
            ));
        } else if (message.contains("得分") || message.contains("高分")) {
            suggestions.addAll(Arrays.asList(
                "提高得分的技巧",
                "卡牌组合策略",
                "风险控制方法",
                "高分策略分享"
            ));
        } else if (message.contains("卡牌") || message.contains("组合")) {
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
     * 获取用户聊天历史
     */
    public IPage<AIChatSession> getUserChatHistory(Long userId, Page<AIChatSession> page) {
        return sessionRepository.findSessionsByUserId(page, userId);
    }
    
    /**
     * 获取会话消息
     */
    public List<AIChatMessage> getSessionMessages(String sessionId) {
        AIChatSession session = sessionRepository.findBySessionId(sessionId);
        if (session != null) {
            return messageRepository.findBySessionId(session.getId());
        }
        return new ArrayList<>();
    }
    
    /**
     * 删除会话
     */
    public void deleteSession(String sessionId, Long userId) {
        AIChatSession session = sessionRepository.findBySessionId(sessionId);
        if (session != null && 
            (session.getUserId() == null || session.getUserId().equals(userId))) {
            messageRepository.deleteBySessionId(session.getId());
            sessionRepository.deleteById(session.getId());
        }
    }
    
    /**
     * 获取AI助手统计信息
     */
    public Map<String, Object> getAIStatistics() {
        Map<String, Object> stats = new HashMap<>();
        
        stats.put("totalSessions", sessionRepository.selectCount(null));
        stats.put("activeSessions", sessionRepository.countActiveSessions());
        stats.put("totalMessages", messageRepository.selectCount(null));
        stats.put("aiMessages", messageRepository.countBySenderType(AIChatMessage.SENDER_AI));
        stats.put("averageResponseTime", messageRepository.findAverageResponseTime());
        stats.put("totalTokensUsed", messageRepository.findTotalTokensUsed());
        
        return stats;
    }
}