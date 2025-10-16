package com.balatro.community.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import dev.langchain4j.data.message.ChatMessage;

import java.util.*;
import java.util.stream.Collectors;

/**
 * RAG (Retrieval-Augmented Generation) 核心服务
 * 负责文档的索引、检索和问答
 */
@Service
public class RAGService {
    
    private static final Logger logger = LoggerFactory.getLogger(RAGService.class);
    
    @Autowired
    private EmbeddingService embeddingService;
    
    @Autowired
    private VectorDatabaseService vectorDatabaseService;
    
    /**
     * 添加文档到RAG系统
     * @param documentId 文档ID
     * @param content 文档内容
     * @param metadata 文档元数据
     */
    public void addDocument(String documentId, String content, Map<String, Object> metadata) {
        try {
            logger.info("添加文档到RAG系统，ID: {}", documentId);
            
            // 生成文档的embedding
            List<Float> embedding = embeddingService.embedText(content);
            
            // 构建payload
            Map<String, Object> payload = new HashMap<>();
            payload.put("content", content);
            payload.put("document_id", documentId);
            payload.put("timestamp", System.currentTimeMillis());
            if (metadata != null) {
                payload.putAll(metadata);
            }
            
            // 存储到向量数据库
            vectorDatabaseService.storeVector(documentId, embedding, payload);
            
            // 获取集合统计信息用于调试
            vectorDatabaseService.getCollectionStats();
            
            logger.info("成功添加文档到RAG系统，ID: {}", documentId);
            
        } catch (Exception e) {
            logger.error("添加文档到RAG系统时发生异常，ID: {}", documentId, e);
            throw new RuntimeException("添加文档到RAG系统时发生异常", e);
        }
    }
    
    /**
     * 批量添加文档到RAG系统
     * @param documents 文档列表
     */
    public void addDocuments(List<Document> documents) {
        try {
            logger.info("批量添加文档到RAG系统，数量: {}", documents.size());
            
            List<VectorDatabaseService.VectorData> vectorDataList = new ArrayList<>();
            
            for (Document doc : documents) {
                // 生成embedding
                List<Float> embedding = embeddingService.embedText(doc.getContent());
                
                // 构建payload
                Map<String, Object> payload = new HashMap<>();
                payload.put("content", doc.getContent());
                payload.put("document_id", doc.getId());
                payload.put("timestamp", System.currentTimeMillis());
                if (doc.getMetadata() != null) {
                    payload.putAll(doc.getMetadata());
                }
                
                vectorDataList.add(new VectorDatabaseService.VectorData(doc.getId(), embedding, payload));
            }
            
            // 批量存储
            vectorDatabaseService.storeVectors(vectorDataList);
            
            logger.info("成功批量添加文档到RAG系统，数量: {}", documents.size());
            
        } catch (Exception e) {
            logger.error("批量添加文档到RAG系统时发生异常", e);
            throw new RuntimeException("批量添加文档到RAG系统时发生异常", e);
        }
    }
    
    /**
     * 检索相关文档
     * @param query 查询文本
     * @param limit 返回结果数量限制
     * @param scoreThreshold 相似度阈值
     * @return 检索结果
     */
    public List<RetrievalResult> retrieveDocuments(String query, int limit, float scoreThreshold) {
        try {
            logger.info("检索相关文档，查询: {}, 限制: {}, 阈值: {}", query, limit, scoreThreshold);
            
            // 生成查询向量
            List<Float> queryVector = embeddingService.embedText(query);
            
            // 执行相似性搜索
            List<VectorDatabaseService.SearchResult> searchResults = vectorDatabaseService.searchSimilar(
                    queryVector, limit, scoreThreshold);
            
            // 转换为检索结果
            List<RetrievalResult> results = searchResults.stream()
                    .map(sr -> new RetrievalResult(
                            sr.getId(),
                            (String) sr.getPayload().get("content"),
                            sr.getScore(),
                            sr.getPayload()
                    ))
                    .collect(Collectors.toList());
            
            logger.info("检索完成，返回结果数量: {}", results.size());
            return results;
            
        } catch (Exception e) {
            logger.error("检索相关文档时发生异常", e);
            throw new RuntimeException("检索相关文档时发生异常", e);
        }
    }
    
    /**
     * 检索相关文档（使用默认参数）
     * @param query 查询文本
     * @return 检索结果
     */
    public List<RetrievalResult> retrieveDocuments(String query) {
        return retrieveDocuments(query, 5, 0.7f);
    }
    
    /**
     * 问答功能
     * @param question 问题
     * @param contextLimit 上下文文档数量限制
     * @return 问答结果
     */
    public QAResult answerQuestion(String question, int contextLimit) {
        try {
            logger.info("处理问答请求，问题: {}", question);
            
            // 检索相关文档
            List<RetrievalResult> contextDocs = retrieveDocuments(question, contextLimit, 0.7f);
            
            // 构建上下文
            StringBuilder context = new StringBuilder();
            for (int i = 0; i < contextDocs.size(); i++) {
                RetrievalResult doc = contextDocs.get(i);
                context.append("文档").append(i + 1).append(" (相似度: ").append(String.format("%.3f", doc.getScore())).append("):\n");
                context.append(doc.getContent()).append("\n\n");
            }
            
            // 构建提示词
            String prompt = buildPrompt(question, context.toString());
            
            // 这里可以集成大语言模型进行回答生成
            // 目前返回检索到的相关文档作为答案
            String answer = "基于检索到的相关文档，以下是相关信息：\n\n" + context.toString();
            
            QAResult result = new QAResult(question, answer, contextDocs, prompt);
            
            logger.info("问答处理完成，返回答案长度: {}", answer.length());
            return result;
            
        } catch (Exception e) {
            logger.error("处理问答请求时发生异常", e);
            throw new RuntimeException("处理问答请求时发生异常", e);
        }
    }
    
    /**
     * 问答功能（使用默认参数）
     * @param question 问题
     * @return 问答结果
     */
    public QAResult answerQuestion(String question) {
        return answerQuestion(question, 3);
    }
    
    /**
     * 生成RAG增强的AI回复
     * @param userMessage 用户消息
     * @param chatHistory 聊天历史
     * @return AI回复
     */
    public String generateRAGResponse(String userMessage, List<ChatMessage> chatHistory) {
        try {
            logger.info("生成RAG增强的AI回复，用户消息: {}", userMessage);
            
            // 首先判断是否为游戏相关问题
            if (!isGameRelatedQuery(userMessage)) {
                logger.info("检测到非游戏相关问题，使用AI模型直接回答: {}", userMessage);
                return generateGeneralAIResponse(userMessage, chatHistory);
            }
            
            // 检索相关文档
            List<RetrievalResult> contextDocs = retrieveDocuments(userMessage, 3, 0.7f);
            
            // 构建上下文
            StringBuilder context = new StringBuilder();
            if (!contextDocs.isEmpty()) {
                context.append("相关游戏信息：\n");
                for (int i = 0; i < contextDocs.size(); i++) {
                    RetrievalResult doc = contextDocs.get(i);
                    context.append("- ").append(doc.getContent()).append("\n");
                }
                context.append("\n");
            }
            
            // 构建聊天历史上下文
            if (chatHistory != null && !chatHistory.isEmpty()) {
                context.append("对话历史：\n");
                for (ChatMessage msg : chatHistory) {
                    if (msg instanceof dev.langchain4j.data.message.UserMessage) {
                        context.append("用户: ").append(((dev.langchain4j.data.message.UserMessage) msg).singleText()).append("\n");
                    } else if (msg instanceof dev.langchain4j.data.message.AiMessage) {
                        context.append("AI: ").append(((dev.langchain4j.data.message.AiMessage) msg).text()).append("\n");
                    }
                }
                context.append("\n");
            }
            
            // 如果找到相关游戏信息，使用RAG增强回复
            if (!contextDocs.isEmpty()) {
                return "基于游戏知识库，我为您提供以下建议：\n\n" + 
                       contextDocs.stream()
                           .map(RetrievalResult::getContent)
                           .collect(Collectors.joining("\n\n"));
            } else {
                // 游戏相关问题但没有找到相关信息，回退到AI模型
                logger.info("游戏相关问题但未找到相关信息，回退到AI模型: {}", userMessage);
                return generateGameRelatedAIResponse(userMessage, chatHistory);
            }
            
        } catch (Exception e) {
            logger.error("生成RAG增强的AI回复时发生异常", e);
            return "抱歉，我在处理您的问题时遇到了技术问题，请稍后再试。";
        }
    }
    
    /**
     * 判断查询是否为游戏相关问题
     * @param query 用户查询
     * @return 是否为游戏相关问题
     */
    private boolean isGameRelatedQuery(String query) {
        String lowerQuery = query.toLowerCase();
        
        // 游戏相关关键词
        String[] gameKeywords = {
            "balatro", "扑克", "牌", "游戏", "卡牌", "roguelike", "策略", "玩法", 
            "规则", "技巧", "攻略", "boss", "小丑", "牌组", "商店", "升级",
            "分数", "回合", "手牌", "弃牌", "抽牌", "盲注", "奖励", "惩罚"
        };
        
        // 通用问题关键词（非游戏相关）
        String[] generalKeywords = {
            "天气", "时间", "日期", "模型", "你是谁", "你是什么", "介绍", "功能",
            "帮助", "使用", "怎么用", "如何", "为什么", "什么", "哪里", "什么时候"
        };
        
        // 检查是否包含通用问题关键词
        for (String keyword : generalKeywords) {
            if (lowerQuery.contains(keyword)) {
                // 如果同时包含游戏关键词，则认为是游戏相关问题
                for (String gameKeyword : gameKeywords) {
                    if (lowerQuery.contains(gameKeyword)) {
                        return true;
                    }
                }
                return false;
            }
        }
        
        // 检查是否包含游戏关键词
        for (String keyword : gameKeywords) {
            if (lowerQuery.contains(keyword)) {
                return true;
            }
        }
        
        // 默认认为是游戏相关问题（保守策略）
        return true;
    }
    
    /**
     * 生成通用AI回复
     * @param userMessage 用户消息
     * @param chatHistory 聊天历史
     * @return AI回复
     */
    private String generateGeneralAIResponse(String userMessage, List<ChatMessage> chatHistory) {
        // 这里应该调用实际的AI模型
        // 目前返回简单的通用回复
        if (userMessage.contains("模型") || userMessage.contains("你是谁") || userMessage.contains("你是什么")) {
            return "我是一个AI助手，专门为Balatro游戏社区提供帮助。我可以回答关于Balatro游戏的问题，也可以处理一些通用问题。如果您有游戏相关的问题，我会基于游戏知识库为您提供专业建议。";
        } else if (userMessage.contains("天气")) {
            return "抱歉，我无法获取实时天气信息。建议您查看天气预报应用或网站获取准确的天气信息。";
        } else if (userMessage.contains("时间") || userMessage.contains("日期")) {
            return "我无法获取实时时间信息。建议您查看设备上的时钟或日历应用。";
        } else {
            return "我理解您的问题，但我主要专注于Balatro游戏相关的问题。如果您有游戏相关的问题，我很乐意为您提供帮助。";
        }
    }
    
    /**
     * 生成游戏相关AI回复（当RAG检索不到相关信息时）
     * @param userMessage 用户消息
     * @param chatHistory 聊天历史
     * @return AI回复
     */
    private String generateGameRelatedAIResponse(String userMessage, List<ChatMessage> chatHistory) {
        // 这里应该调用实际的AI模型，并告知它是Balatro游戏专家
        return "我理解您关于Balatro游戏的问题，但暂时没有找到相关的详细信息。作为Balatro游戏AI助手，我建议您：\n\n" +
               "1. 尝试更具体地描述您的问题\n" +
               "2. 询问关于游戏机制、卡牌、策略等具体内容\n" +
               "3. 如果您是新手，可以询问游戏基础玩法\n\n" +
               "我会尽力为您提供准确的游戏指导！";
    }
    
    /**
     * 删除文档
     * @param documentId 文档ID
     */
    public void removeDocument(String documentId) {
        try {
            logger.info("删除文档，ID: {}", documentId);
            
            vectorDatabaseService.deleteVector(documentId);
            
            logger.info("成功删除文档，ID: {}", documentId);
            
        } catch (Exception e) {
            logger.error("删除文档时发生异常，ID: {}", documentId, e);
            throw new RuntimeException("删除文档时发生异常", e);
        }
    }
    
    /**
     * 获取文档列表
     * @param page 页码
     * @param size 每页大小
     * @return 文档列表结果
     */
    public DocumentListResult getDocuments(int page, int size) {
        try {
            logger.info("获取文档列表，页码: {}, 大小: {}", page, size);
            
            // 从向量数据库获取文档列表
            List<Map<String, Object>> documents = vectorDatabaseService.getDocuments(page, size);
            long total = vectorDatabaseService.getDocumentCount();
            
            // 转换为Document对象
            List<Document> documentList = documents.stream()
                    .map(doc -> {
                        String id = (String) doc.get("document_id");
                        String content = (String) doc.get("content");
                        
                        // 构建元数据
                        Map<String, Object> metadata = new HashMap<>();
                        metadata.put("filename", doc.get("filename"));
                        metadata.put("type", doc.get("type"));
                        metadata.put("size", doc.get("size"));
                        metadata.put("uploadTime", doc.get("uploadTime"));
                        metadata.put("timestamp", doc.get("timestamp"));
                        
                        return new Document(id, content, metadata);
                    })
                    .collect(Collectors.toList());
            
            DocumentListResult result = new DocumentListResult();
            result.setDocuments(documentList);
            result.setTotal(total);
            
            logger.info("获取文档列表成功，总数: {}, 当前页: {}", total, documentList.size());
            
            return result;
            
        } catch (Exception e) {
            logger.error("获取文档列表时发生异常", e);
            throw new RuntimeException("获取文档列表时发生异常", e);
        }
    }
    
    /**
     * 获取系统统计信息
     * @return 统计信息
     */
    public RAGStats getStats() {
        try {
            VectorDatabaseService.CollectionInfo collectionInfo = vectorDatabaseService.getCollectionInfo();
            
            return new RAGStats(
                    collectionInfo.getVectorsCount(),
                    collectionInfo.getIndexedVectorsCount(),
                    collectionInfo.getVectorSize()
            );
            
        } catch (Exception e) {
            logger.error("获取系统统计信息时发生异常", e);
            throw new RuntimeException("获取系统统计信息时发生异常", e);
        }
    }
    
    /**
     * 构建提示词
     * @param question 问题
     * @param context 上下文
     * @return 提示词
     */
    private String buildPrompt(String question, String context) {
        return String.format(
                "基于以下上下文信息回答问题：\n\n" +
                "上下文：\n%s\n\n" +
                "问题：%s\n\n" +
                "请根据上下文信息提供准确、详细的答案。",
                context, question
        );
    }
    
    /**
     * 文档类
     */
    public static class Document {
        private String id;
        private String content;
        private Map<String, Object> metadata;
        
        public Document(String id, String content, Map<String, Object> metadata) {
            this.id = id;
            this.content = content;
            this.metadata = metadata;
        }
        
        // Getters and Setters
        public String getId() { return id; }
        public void setId(String id) { this.id = id; }
        public String getContent() { return content; }
        public void setContent(String content) { this.content = content; }
        public Map<String, Object> getMetadata() { return metadata; }
        public void setMetadata(Map<String, Object> metadata) { this.metadata = metadata; }
    }
    
    /**
     * 检索结果类
     */
    public static class RetrievalResult {
        private String documentId;
        private String content;
        private float score;
        private Map<String, Object> metadata;
        
        public RetrievalResult(String documentId, String content, float score, Map<String, Object> metadata) {
            this.documentId = documentId;
            this.content = content;
            this.score = score;
            this.metadata = metadata;
        }
        
        // Getters and Setters
        public String getDocumentId() { return documentId; }
        public void setDocumentId(String documentId) { this.documentId = documentId; }
        public String getContent() { return content; }
        public void setContent(String content) { this.content = content; }
        public float getScore() { return score; }
        public void setScore(float score) { this.score = score; }
        public Map<String, Object> getMetadata() { return metadata; }
        public void setMetadata(Map<String, Object> metadata) { this.metadata = metadata; }
    }
    
    /**
     * 问答结果类
     */
    public static class QAResult {
        private String question;
        private String answer;
        private List<RetrievalResult> contextDocs;
        private String prompt;
        
        public QAResult(String question, String answer, List<RetrievalResult> contextDocs, String prompt) {
            this.question = question;
            this.answer = answer;
            this.contextDocs = contextDocs;
            this.prompt = prompt;
        }
        
        // Getters and Setters
        public String getQuestion() { return question; }
        public void setQuestion(String question) { this.question = question; }
        public String getAnswer() { return answer; }
        public void setAnswer(String answer) { this.answer = answer; }
        public List<RetrievalResult> getContextDocs() { return contextDocs; }
        public void setContextDocs(List<RetrievalResult> contextDocs) { this.contextDocs = contextDocs; }
        public String getPrompt() { return prompt; }
        public void setPrompt(String prompt) { this.prompt = prompt; }
    }
    
    /**
     * RAG统计信息类
     */
    public static class RAGStats {
        private long totalDocuments;
        private long indexedDocuments;
        private int vectorSize;
        
        public RAGStats(long totalDocuments, long indexedDocuments, int vectorSize) {
            this.totalDocuments = totalDocuments;
            this.indexedDocuments = indexedDocuments;
            this.vectorSize = vectorSize;
        }
        
        // Getters and Setters
        public long getTotalDocuments() { return totalDocuments; }
        public void setTotalDocuments(long totalDocuments) { this.totalDocuments = totalDocuments; }
        public long getIndexedDocuments() { return indexedDocuments; }
        public void setIndexedDocuments(long indexedDocuments) { this.indexedDocuments = indexedDocuments; }
        public int getVectorSize() { return vectorSize; }
        public void setVectorSize(int vectorSize) { this.vectorSize = vectorSize; }
    }
    
    /**
     * 文档列表结果类
     */
    public static class DocumentListResult {
        private List<Document> documents;
        private long total;
        
        public DocumentListResult() {}
        
        public DocumentListResult(List<Document> documents, long total) {
            this.documents = documents;
            this.total = total;
        }
        
        // Getters and Setters
        public List<Document> getDocuments() { return documents; }
        public void setDocuments(List<Document> documents) { this.documents = documents; }
        public long getTotal() { return total; }
        public void setTotal(long total) { this.total = total; }
    }
}