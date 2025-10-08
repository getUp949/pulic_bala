package com.balatro.community.controller;

import com.balatro.community.dto.AIChatRequest;
import com.balatro.community.dto.AIChatResponse;
import com.balatro.community.service.AiAssistantService;
import com.balatro.community.service.SystemConfigService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.*;

/**
 * AI助手记忆功能测试控制器
 * 用于测试和验证AI助手的记忆功能
 */
@RestController
@RequestMapping("/test/ai/memory")
@CrossOrigin(origins = "*")
public class AIMemoryTestController {
    
    @Autowired
    private AiAssistantService aiAssistantService;
    
    @Autowired
    private SystemConfigService configService;
    
    /**
     * 执行记忆功能测试
     */
    @PostMapping("/test")
    public ResponseEntity<?> testMemoryFunction(@RequestBody MemoryTestRequest request) {
        try {
            // 检查AI助手是否启用
            if (!configService.isAiAssistantEnabled()) {
                return ResponseEntity.badRequest().body(Map.of(
                    "success", false,
                    "message", "AI助手功能未启用，请先启用AI助手功能"
                ));
            }
            
            List<TestResult> results = new ArrayList<>();
            String sessionId = request.getSessionId() != null ? request.getSessionId() : "test_session_" + System.currentTimeMillis();
            
            // 执行测试场景
            for (TestScenario scenario : request.getScenarios()) {
                TestResult result = executeTestScenario(sessionId, scenario);
                results.add(result);
            }
            
            // 计算测试统计
            long successCount = results.stream().mapToLong(r -> r.isSuccess() ? 1 : 0).sum();
            long totalCount = results.size();
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("sessionId", sessionId);
            response.put("totalTests", totalCount);
            response.put("successCount", successCount);
            response.put("failureCount", totalCount - successCount);
            response.put("successRate", totalCount > 0 ? (double) successCount / totalCount * 100 : 0);
            response.put("testResults", results);
            response.put("timestamp", System.currentTimeMillis());
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                "success", false,
                "message", "测试执行失败: " + e.getMessage(),
                "error", e.getClass().getSimpleName()
            ));
        }
    }
    
    /**
     * 执行单个测试场景
     */
    private TestResult executeTestScenario(String sessionId, TestScenario scenario) {
        TestResult result = new TestResult();
        result.setScenarioName(scenario.getName());
        result.setDescription(scenario.getDescription());
        
        try {
            List<MessageExchange> exchanges = new ArrayList<>();
            
            // 执行对话序列
            for (String userMessage : scenario.getMessages()) {
                // 发送用户消息
                AIChatRequest chatRequest = new AIChatRequest();
                chatRequest.setMessage(userMessage);
                chatRequest.setSessionId(sessionId);
                
                AIChatResponse response = aiAssistantService.processChatRequest(chatRequest, null);
                
                MessageExchange exchange = new MessageExchange();
                exchange.setUserMessage(userMessage);
                exchange.setAiResponse(response.getMessage());
                exchange.setTimestamp(System.currentTimeMillis());
                exchanges.add(exchange);
            }
            
            result.setExchanges(exchanges);
            
            // 验证记忆功能
            boolean memoryWorking = validateMemoryFunction(scenario, exchanges);
            result.setSuccess(memoryWorking);
            result.setMessage(memoryWorking ? "记忆功能正常" : "记忆功能异常");
            
        } catch (Exception e) {
            result.setSuccess(false);
            result.setMessage("测试执行异常: " + e.getMessage());
            result.setError(e.getClass().getSimpleName());
        }
        
        return result;
    }
    
    /**
     * 验证记忆功能
     */
    private boolean validateMemoryFunction(TestScenario scenario, List<MessageExchange> exchanges) {
        // 检查是否有足够的对话轮次
        if (exchanges.size() < scenario.getMessages().size()) {
            return false;
        }
        
        // 根据测试类型进行不同的验证
        switch (scenario.getType()) {
            case "context_continuity":
                return validateContextContinuity(scenario, exchanges);
            case "fact_recall":
                return validateFactRecall(scenario, exchanges);
            case "reference_previous":
                return validateReferencePrevious(scenario, exchanges);
            case "conversation_flow":
                return validateConversationFlow(scenario, exchanges);
            default:
                return true; // 默认通过
        }
    }
    
    /**
     * 验证上下文连续性
     */
    private boolean validateContextContinuity(TestScenario scenario, List<MessageExchange> exchanges) {
        // 检查AI是否在后续回复中提到了之前的内容
        if (exchanges.size() < 2) return false;
        
        String lastAiResponse = exchanges.get(exchanges.size() - 1).getAiResponse();
        
        // 简单的关键词匹配验证
        return lastAiResponse.toLowerCase().contains("之前") || 
               lastAiResponse.toLowerCase().contains("刚才") ||
               lastAiResponse.toLowerCase().contains("前面");
    }
    
    /**
     * 验证事实回忆
     */
    private boolean validateFactRecall(TestScenario scenario, List<MessageExchange> exchanges) {
        // 检查AI是否能够回忆起之前提到的事实
        if (exchanges.size() < 2) return false;
        
        String firstUserMessage = exchanges.get(0).getUserMessage();
        String lastAiResponse = exchanges.get(exchanges.size() - 1).getAiResponse();
        
        // 提取第一个消息中的关键信息
        String[] keywords = extractKeywords(firstUserMessage);
        
        // 检查最后一个回复是否包含这些关键词
        for (String keyword : keywords) {
            if (lastAiResponse.toLowerCase().contains(keyword.toLowerCase())) {
                return true;
            }
        }
        
        return false;
    }
    
    /**
     * 验证引用之前的内容
     */
    private boolean validateReferencePrevious(TestScenario scenario, List<MessageExchange> exchanges) {
        // 检查AI是否引用了之前的具体内容
        if (exchanges.size() < 2) return false;
        
        String lastAiResponse = exchanges.get(exchanges.size() - 1).getAiResponse();
        
        // 检查是否包含引用性词汇
        String[] referenceWords = {"之前提到", "刚才说", "前面", "之前", "刚才"};
        
        for (String word : referenceWords) {
            if (lastAiResponse.contains(word)) {
                return true;
            }
        }
        
        return false;
    }
    
    /**
     * 验证对话流程
     */
    private boolean validateConversationFlow(TestScenario scenario, List<MessageExchange> exchanges) {
        // 检查对话是否连贯，AI回复是否合理
        if (exchanges.size() < 2) return false;
        
        // 简单的长度和内容检查
        for (MessageExchange exchange : exchanges) {
            if (exchange.getAiResponse().length() < 10) {
                return false; // AI回复太短，可能有问题
            }
        }
        
        return true;
    }
    
    /**
     * 提取关键词
     */
    private String[] extractKeywords(String text) {
        // 简单的关键词提取
        return text.replaceAll("[，。！？；：]", " ").split("\\s+");
    }
    
    /**
     * 获取预定义的测试场景
     */
    @GetMapping("/scenarios")
    public ResponseEntity<?> getPredefinedScenarios() {
        List<TestScenario> scenarios = createPredefinedScenarios();
        return ResponseEntity.ok(Map.of(
            "success", true,
            "scenarios", scenarios,
            "count", scenarios.size()
        ));
    }
    
    /**
     * 创建预定义的测试场景
     */
    private List<TestScenario> createPredefinedScenarios() {
        List<TestScenario> scenarios = new ArrayList<>();
        
        // 场景1：上下文连续性测试
        TestScenario scenario1 = new TestScenario();
        scenario1.setName("上下文连续性测试");
        scenario1.setType("context_continuity");
        scenario1.setDescription("测试AI是否能记住对话上下文");
        scenario1.setMessages(Arrays.asList(
            "我的名字是张三，我喜欢玩Balatro游戏",
            "你能记住我的名字吗？",
            "我刚才说我叫什么名字？"
        ));
        scenarios.add(scenario1);
        
        // 场景2：事实回忆测试
        TestScenario scenario2 = new TestScenario();
        scenario2.setName("事实回忆测试");
        scenario2.setType("fact_recall");
        scenario2.setDescription("测试AI是否能回忆起之前提到的事实");
        scenario2.setMessages(Arrays.asList(
            "我今天买了一张新的Balatro卡牌，叫做'小丑王'",
            "这张卡牌有什么特殊效果？",
            "我刚才提到的那张卡牌叫什么名字？"
        ));
        scenarios.add(scenario2);
        
        // 场景3：引用测试
        TestScenario scenario3 = new TestScenario();
        scenario3.setName("引用测试");
        scenario3.setType("reference_previous");
        scenario3.setDescription("测试AI是否能引用之前的内容");
        scenario3.setMessages(Arrays.asList(
            "我最近在玩Balatro的困难模式",
            "困难模式有什么特点？",
            "你刚才提到的困难模式，我应该怎么准备？"
        ));
        scenarios.add(scenario3);
        
        // 场景4：复杂对话流程测试
        TestScenario scenario4 = new TestScenario();
        scenario4.setName("复杂对话流程测试");
        scenario4.setType("conversation_flow");
        scenario4.setDescription("测试复杂对话场景中的记忆功能");
        scenario4.setMessages(Arrays.asList(
            "我想学习Balatro的得分技巧",
            "你能给我一些建议吗？",
            "我听说小丑牌很重要，是这样吗？",
            "你刚才说的得分技巧中，哪个最重要？",
            "如果我没有小丑牌，应该怎么办？"
        ));
        scenarios.add(scenario4);
        
        return scenarios;
    }
    
    /**
     * 测试请求类
     */
    public static class MemoryTestRequest {
        private String sessionId;
        private List<TestScenario> scenarios;
        
        // Getters and Setters
        public String getSessionId() { return sessionId; }
        public void setSessionId(String sessionId) { this.sessionId = sessionId; }
        public List<TestScenario> getScenarios() { return scenarios; }
        public void setScenarios(List<TestScenario> scenarios) { this.scenarios = scenarios; }
    }
    
    /**
     * 测试场景类
     */
    public static class TestScenario {
        private String name;
        private String type;
        private String description;
        private List<String> messages;
        
        // Getters and Setters
        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
        public String getType() { return type; }
        public void setType(String type) { this.type = type; }
        public String getDescription() { return description; }
        public void setDescription(String description) { this.description = description; }
        public List<String> getMessages() { return messages; }
        public void setMessages(List<String> messages) { this.messages = messages; }
    }
    
    /**
     * 测试结果类
     */
    public static class TestResult {
        private String scenarioName;
        private String description;
        private boolean success;
        private String message;
        private String error;
        private List<MessageExchange> exchanges;
        
        // Getters and Setters
        public String getScenarioName() { return scenarioName; }
        public void setScenarioName(String scenarioName) { this.scenarioName = scenarioName; }
        public String getDescription() { return description; }
        public void setDescription(String description) { this.description = description; }
        public boolean isSuccess() { return success; }
        public void setSuccess(boolean success) { this.success = success; }
        public String getMessage() { return message; }
        public void setMessage(String message) { this.message = message; }
        public String getError() { return error; }
        public void setError(String error) { this.error = error; }
        public List<MessageExchange> getExchanges() { return exchanges; }
        public void setExchanges(List<MessageExchange> exchanges) { this.exchanges = exchanges; }
    }
    
    /**
     * 消息交换类
     */
    public static class MessageExchange {
        private String userMessage;
        private String aiResponse;
        private long timestamp;
        
        // Getters and Setters
        public String getUserMessage() { return userMessage; }
        public void setUserMessage(String userMessage) { this.userMessage = userMessage; }
        public String getAiResponse() { return aiResponse; }
        public void setAiResponse(String aiResponse) { this.aiResponse = aiResponse; }
        public long getTimestamp() { return timestamp; }
        public void setTimestamp(long timestamp) { this.timestamp = timestamp; }
    }
}
