package com.balatro.community.service;

import dev.langchain4j.data.message.ChatMessage;
import dev.langchain4j.model.chat.ChatLanguageModel;
import dev.langchain4j.model.openai.OpenAiChatModel;
import dev.langchain4j.model.anthropic.AnthropicChatModel;
import dev.langchain4j.model.ollama.OllamaChatModel;
import dev.langchain4j.model.azure.AzureOpenAiChatModel;

import dev.langchain4j.data.message.SystemMessage;
import dev.langchain4j.data.message.UserMessage;
import dev.langchain4j.data.message.AiMessage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.List;
import java.util.ArrayList;

/**
 * AI模型服务类
 * 负责与各种AI模型进行交互
 */
@Service
public class AIModelService {
    
    @Autowired
    private SystemConfigService configService;
    
    private ChatLanguageModel chatModel;
    private String currentModel;
    
    /**
     * 获取聊天模型实例
     */
    private ChatLanguageModel getChatModel() {
        String model = configService.getAiAssistantModel();
        String apiKey = configService.getAiAssistantApiKey();
        
        // 如果模型没有变化且已初始化，直接返回
        if (chatModel != null && model.equals(currentModel)) {
            return chatModel;
        }
        
        // 根据配置创建新的模型实例
        if (model.startsWith("gpt-")) {
            chatModel = OpenAiChatModel.builder()
                    .apiKey(apiKey)
                    .modelName(model)
                    .temperature(0.7)
                    .maxTokens(2000)
                    .timeout(Duration.ofSeconds(60))
                    .build();
        } else if (model.startsWith("claude-")) {
            chatModel = AnthropicChatModel.builder()
                    .apiKey(apiKey)
                    .modelName(model)
                    .temperature(0.7)
                    .maxTokens(2000)
                    .timeout(Duration.ofSeconds(60))
                    .build();
        } else if (model.startsWith("azure-")) {
            // Azure OpenAI配置
            String azureEndpoint = configService.getConfigValue("azure_openai_endpoint", "");
            String azureApiKey = configService.getConfigValue("azure_openai_api_key", apiKey);
            String azureDeploymentName = configService.getConfigValue("azure_deployment_name", model);
            
            chatModel = AzureOpenAiChatModel.builder()
                    .endpoint(azureEndpoint)
                    .apiKey(azureApiKey)
                    .deploymentName(azureDeploymentName)
                    .temperature(0.7)
                    .maxTokens(2000)
                    .timeout(Duration.ofSeconds(60))
                    .build();
        } else if (model.startsWith("ollama-")) {
            // 本地Ollama模型
            String ollamaBaseUrl = configService.getConfigValue("ollama_base_url", "http://localhost:11434");
            String ollamaModel = model.substring(7); // 移除 "ollama-" 前缀
            
            chatModel = OllamaChatModel.builder()
                    .baseUrl(ollamaBaseUrl)
                    .modelName(ollamaModel)
                    .temperature(0.7)
                    .timeout(Duration.ofSeconds(60))
                    .build();
        } else if (model.startsWith("qwen-")) {
            // Qwen模型 - 通过Ollama使用
            String ollamaBaseUrl = configService.getConfigValue("ollama_base_url", "http://localhost:11434");
            String qwenModel = model.substring(5); // 移除 "qwen-" 前缀
            
            chatModel = OllamaChatModel.builder()
                    .baseUrl(ollamaBaseUrl)
                    .modelName(qwenModel)
                    .temperature(0.7)
                    .timeout(Duration.ofSeconds(60))
                    .build();
        } else {
            // 默认使用OpenAI
            chatModel = OpenAiChatModel.builder()
                    .apiKey(apiKey)
                    .modelName("gpt-3.5-turbo")
                    .temperature(0.7)
                    .maxTokens(2000)
                    .timeout(Duration.ofSeconds(60))
                    .build();
        }
        
        currentModel = model;
        return chatModel;
    }
    
    /**
     * 生成AI回复
     */
    public String generateResponse(String userMessage, List<ChatMessage> chatHistory) {
        try {
            if (!configService.isAiAssistantEnabled()) {
                return "AI助手功能当前已禁用，请联系管理员启用。";
            }
            
            ChatLanguageModel model = getChatModel();
            if (model == null) {
                return "AI模型配置错误，请检查配置。";
            }
            
            // 构建消息列表
            List<ChatMessage> messages = new ArrayList<>();
            
            // 添加系统提示
            messages.add(SystemMessage.from(getSystemPrompt()));
            
            // 添加聊天历史
            messages.addAll(chatHistory);
            
            // 添加当前用户消息
            messages.add(UserMessage.from(userMessage));
            
            // 生成回复
            AiMessage response = model.generate(messages).content();
            return response.text();
            
        } catch (Exception e) {
            System.err.println("生成AI回复时出错: " + e.getMessage());
            e.printStackTrace();
            return "抱歉，我遇到了一些技术问题，请稍后再试。";
        }
    }
    
    /**
     * 分析卡牌组合
     */
    public String analyzeCards(List<String> cards, String gameState) {
        try {
            String prompt = String.format(
                "作为Balatro游戏专家，请分析以下卡牌组合：\n" +
                "卡牌：%s\n" +
                "游戏状态：%s\n\n" +
                "请从以下角度进行分析：\n" +
                "1. 卡牌组合的得分潜力\n" +
                "2. 风险与收益评估\n" +
                "3. 建议的玩法策略\n" +
                "4. 可能的改进方向\n\n" +
                "请用简洁明了的中文回答。",
                String.join(", ", cards),
                gameState
            );
            
            return generateResponse(prompt, new ArrayList<>());
        } catch (Exception e) {
            return "分析卡牌组合时出错：" + e.getMessage();
        }
    }
    
    /**
     * 生成策略建议
     */
    public String generateStrategyAdvice(String gameState, String difficulty, String playerLevel) {
        try {
            String prompt = String.format(
                "作为Balatro游戏策略专家，请为以下情况提供建议：\n" +
                "游戏状态：%s\n" +
                "难度：%s\n" +
                "玩家水平：%s\n\n" +
                "请提供针对性的策略建议，包括：\n" +
                "1. 当前阶段的主要目标\n" +
                "2. 卡牌选择建议\n" +
                "3. 风险控制策略\n" +
                "4. 长期规划建议\n\n" +
                "请用简洁明了的中文回答。",
                gameState,
                difficulty,
                playerLevel
            );
            
            return generateResponse(prompt, new ArrayList<>());
        } catch (Exception e) {
            return "生成策略建议时出错：" + e.getMessage();
        }
    }
    
    /**
     * 生成新手指导
     */
    public String generateNewbieGuide(String specificQuestion) {
        try {
            String prompt = String.format(
                "作为Balatro游戏新手指导专家，请回答以下问题：\n" +
                "问题：%s\n\n" +
                "请提供详细的新手指导，包括：\n" +
                "1. 基本概念解释\n" +
                "2. 操作步骤说明\n" +
                "3. 常见误区提醒\n" +
                "4. 进阶建议\n\n" +
                "请用通俗易懂的中文回答，适合新手理解。",
                specificQuestion
            );
            
            return generateResponse(prompt, new ArrayList<>());
        } catch (Exception e) {
            return "生成新手指导时出错：" + e.getMessage();
        }
    }
    
    /**
     * 生成得分技巧
     */
    public String generateScoringTips(String currentSituation) {
        try {
            String prompt = String.format(
                "作为Balatro游戏得分专家，请为以下情况提供得分技巧：\n" +
                "当前情况：%s\n\n" +
                "请提供实用的得分技巧，包括：\n" +
                "1. 卡牌组合优化\n" +
                "2. 时机把握技巧\n" +
                "3. 风险与收益平衡\n" +
                "4. 特殊情况处理\n\n" +
                "请用简洁实用的中文回答。",
                currentSituation
            );
            
            return generateResponse(prompt, new ArrayList<>());
        } catch (Exception e) {
            return "生成得分技巧时出错：" + e.getMessage();
        }
    }
    
    /**
     * 估算token数量
     */
    public int estimateTokens(String text) {
        // 简单的token估算：中文字符按1.5个token计算，英文按0.75个token计算
        int chineseChars = 0;
        int englishChars = 0;
        
        for (char c : text.toCharArray()) {
            if (c >= 0x4E00 && c <= 0x9FFF) {
                chineseChars++;
            } else if ((c >= 'a' && c <= 'z') || (c >= 'A' && c <= 'Z')) {
                englishChars++;
            }
        }
        
        return (int) (chineseChars * 1.5 + englishChars * 0.75 + text.length() * 0.1);
    }
    
    /**
     * 获取系统提示词
     */
    private String getSystemPrompt() {
        return "你是一个专业的Balatro游戏AI助手。Balatro是一款以扑克牌为基础的roguelike游戏。" +
               "你的任务是帮助玩家理解游戏机制、提供策略建议、分析卡牌组合，并回答各种游戏相关问题。" +
               "请始终保持友好、专业的态度，用简洁明了的中文回答用户的问题。" +
               "如果遇到不确定的问题，请诚实说明并建议用户查阅游戏官方资料。";
    }
    
    /**
     * 测试AI模型连接
     */
    public boolean testConnection() {
        try {
            ChatLanguageModel model = getChatModel();
            if (model == null) {
                return false;
            }
            
            String testResponse = model.generate("你好，请简单回复'连接成功'");
            return testResponse != null && !testResponse.isEmpty();
        } catch (Exception e) {
            System.err.println("测试AI模型连接失败: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * 获取当前模型信息
     */
    public String getCurrentModelInfo() {
        return String.format("当前模型: %s, 状态: %s", 
                currentModel != null ? currentModel : "未配置",
                testConnection() ? "正常" : "异常");
    }
}