package com.example.qakb.config;

import org.springframework.ai.chroma.ChromaApi;
import org.springframework.ai.chroma.ChromaVectorStore;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class VectorStoreConfig {

    @Bean
    public ChromaVectorStore chromaVectorStore(EmbeddingModel embeddingModel, ChromaApi chromaApi) {
        return ChromaVectorStore.builder(embeddingModel)
                .chromaApi(chromaApi)
                .collectionName("knowledge-base")
                .initializeSchema(true)
                .build();
    }
}
