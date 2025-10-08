package com.balatro.community.config;

// import dev.langchain4j.model.chat.ChatLanguageModel;
import dev.langchain4j.model.embedding.EmbeddingModel;
// import dev.langchain4j.model.openai.OpenAiChatModel;
// import dev.langchain4j.model.openai.OpenAiEmbeddingModel;
// import dev.langchain4j.model.openai.OpenAiModerationModel;
import dev.langchain4j.store.embedding.EmbeddingStore;
import dev.langchain4j.store.embedding.inmemory.InMemoryEmbeddingStore;
import dev.langchain4j.store.embedding.EmbeddingStoreIngestor;
import dev.langchain4j.data.segment.TextSegment;
// import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * LangChain4j配置类
 */
@Configuration
public class LangChain4jConfig {

    // @Value("${langchain4j.openai.api-key:}")
    // private String openAiApiKey;

    // @Value("${langchain4j.openai.base-url:https://api.openai.com/v1}")
    // private String openAiBaseUrl;

    // @Value("${langchain4j.openai.model:gpt-3.5-turbo}")
    // private String openAiModel;

    // @Value("${langchain4j.openai.temperature:0.7}")
    // private Double temperature;

    // @Value("${langchain4j.openai.max-tokens:1000}")
    // private Integer maxTokens;

    /**
     * 配置OpenAI聊天模型
     */
    // @Bean
    // public ChatLanguageModel chatLanguageModel() {
    //     return OpenAiChatModel.builder()
    //             .apiKey(openAiApiKey)
    //             .baseUrl(openAiBaseUrl)
    //             .modelName(openAiModel)
    //             .temperature(temperature)
    //             .maxTokens(maxTokens)
    //             .build();
    // }

    /**
     * 配置OpenAI嵌入模型
     */
    // @Bean
    // public EmbeddingModel embeddingModel() {
    //     return OpenAiEmbeddingModel.builder()
    //             .apiKey(openAiApiKey)
    //             .baseUrl(openAiBaseUrl)
    //             .modelName("text-embedding-ada-002")
    //             .build();
    // }

    /**
     * 配置内容审核模型
     */
    // @Bean
    // public OpenAiModerationModel moderationModel() {
    //     return OpenAiModerationModel.builder()
    //             .apiKey(openAiApiKey)
    //             .baseUrl(openAiBaseUrl)
    //             .build();
    // }

    /**
     * 配置内存嵌入存储
     */
    @Bean
    public EmbeddingStore<TextSegment> embeddingStore() {
        return new InMemoryEmbeddingStore<>();
    }
    
    /**
     * 配置嵌入存储摄取器
     */
    @ConditionalOnBean(EmbeddingModel.class)
    @Bean
    public EmbeddingStoreIngestor embeddingStoreIngestor(EmbeddingStore<TextSegment> embeddingStore, EmbeddingModel embeddingModel) {
        return EmbeddingStoreIngestor.builder()
                .embeddingStore(embeddingStore)
                .embeddingModel(embeddingModel)
                .build();
    }
}



