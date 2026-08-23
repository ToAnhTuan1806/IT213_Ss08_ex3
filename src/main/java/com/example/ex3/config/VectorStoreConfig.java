package com.example.ex3.config;

import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.vectorstore.SimpleVectorStore;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

/**
 * Cau hinh cac Bean VectorStore, EmbeddingModel va ChatModel
 */
@Configuration
public class VectorStoreConfig {

    @Bean
    @Primary
    public EmbeddingModel embeddingModel() {
        return new SemanticEmbeddingModel();
    }

    @Bean
    @Primary
    public VectorStore vectorStore(EmbeddingModel embeddingModel) {
        return SimpleVectorStore.builder(embeddingModel).build();
    }

    @Bean
    @Primary
    public ChatModel chatModel() {
        return new LocalFallbackChatModel();
    }
}
