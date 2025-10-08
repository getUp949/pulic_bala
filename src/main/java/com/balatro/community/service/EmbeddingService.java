package com.balatro.community.service;

import dev.langchain4j.data.embedding.Embedding;
import dev.langchain4j.model.embedding.EmbeddingModel;
import dev.langchain4j.model.openai.OpenAiEmbeddingModel;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 阿里百炼平台Embedding服务（OpenAI兼容模式 via LangChain4j）
 * 将文本转换为向量表示
 */
@Service
public class EmbeddingService {

    private static final Logger logger = LoggerFactory.getLogger(EmbeddingService.class);

    @Value("${dashscope.api-key}")
    private String apiKey;

    @Value("${dashscope.base-url}")
    private String baseUrl;

    @Value("${dashscope.embedding.model}")
    private String model;

    private volatile EmbeddingModel embeddingModel; // 延迟初始化

    private EmbeddingModel getOrCreateModel() {
        if (embeddingModel == null) {
            synchronized (this) {
                if (embeddingModel == null) {
                    embeddingModel = OpenAiEmbeddingModel.builder()
                            .apiKey(apiKey)
                            .baseUrl(baseUrl)
                            .modelName(model)
                            .build();
                }
            }
        }
        return embeddingModel;
    }

    /**
     * 将文本转换为向量
     * @param text 输入文本
     * @return 向量数组
     */
    public List<Float> embedText(String text) {
        if (text == null || text.trim().isEmpty()) {
            throw new IllegalArgumentException("输入文本不能为空");
        }

        if (apiKey == null || apiKey.trim().isEmpty()) {
            throw new RuntimeException("DashScope API Key 未配置");
        }

        logger.info("开始为文本生成embedding: {}", text.substring(0, Math.min(100, text.length())));

        Embedding embedding = getOrCreateModel().embed(text).content();
        List<Float> vector = new ArrayList<>(embedding.vectorAsList());
        logger.info("成功生成embedding，向量维度: {}", vector.size());
        return vector;
    }

    /**
     * 批量将文本转换为向量
     * @param texts 输入文本列表
     * @return 向量列表
     */
    public List<List<Float>> embedTexts(List<String> texts) {
        if (texts == null || texts.isEmpty()) {
            throw new IllegalArgumentException("输入文本列表不能为空");
        }

        List<List<Float>> embeddings = new ArrayList<>();
        for (String text : texts) {
            embeddings.add(embedText(text));
        }

        return embeddings;
    }

    /**
     * 获取embedding维度
     * @return 向量维度
     */
    public int getEmbeddingDimension() {
        return 1536; // 阿里百炼 text-embedding-v1 模型的维度
    }

    /**
     * 生成embedding并存储到向量数据库
     * @param content 文本内容
     * @param metadata 元数据字符串
     * @return 存储的向量ID
     */
    public String embedAndStore(String content, String metadata) {
        try {
            // 生成embedding
            List<Float> embedding = embedText(content);

            // 生成唯一ID
            String id = "doc_" + System.currentTimeMillis() + "_" + content.hashCode();

            // 解析元数据
            Map<String, Object> payload = parseMetadataString(metadata);
            payload.put("content", content);

            // 存储到向量数据库（由调用方处理）
            logger.info("生成embedding完成，ID: {}, 向量维度: {}", id, embedding.size());

            return id;
        } catch (Exception e) {
            logger.error("embedAndStore操作失败", e);
            throw new RuntimeException("embedAndStore操作失败", e);
        }
    }

    /**
     * 解析元数据字符串
     */
    private Map<String, Object> parseMetadataString(String metadataString) {
        Map<String, Object> metadata = new HashMap<>();
        if (metadataString != null && !metadataString.trim().isEmpty()) {
            String[] pairs = metadataString.split(";");
            for (String pair : pairs) {
                if (pair.contains("=")) {
                    String[] keyValue = pair.split("=", 2);
                    if (keyValue.length == 2) {
                        metadata.put(keyValue[0].trim(), keyValue[1].trim());
                    }
                }
            }
        }
        return metadata;
    }

    /**
     * 获取已存储的向量数量（用于统计）
     */
    public long getStoredSegmentsCount() {
        return 0;
    }
}