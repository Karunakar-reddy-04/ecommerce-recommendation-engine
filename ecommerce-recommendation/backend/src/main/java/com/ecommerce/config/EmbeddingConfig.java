package com.ecommerce.config;

import dev.langchain4j.model.embedding.EmbeddingModel;
import dev.langchain4j.model.openai.OpenAiEmbeddingModel;
import dev.langchain4j.store.embedding.EmbeddingStore;
import dev.langchain4j.store.embedding.pgvector.PgVectorEmbeddingStore;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.ecommerce.model.Product;

@Configuration
@Slf4j
public class EmbeddingConfig {

    @Value("${langchain4j.open-ai.api-key}")
    private String openAiApiKey;

    @Value("${langchain4j.open-ai.embedding-model-name:text-embedding-ada-002}")
    private String embeddingModelName;

    @Value("${spring.datasource.url}")
    private String datasourceUrl;

    @Value("${spring.datasource.username}")
    private String datasourceUsername;

    @Value("${spring.datasource.password}")
    private String datasourcePassword;

    /**
     * OpenAI embedding model bean — used to convert text to 1536-dim vectors
     * Model: text-embedding-ada-002 (cost-effective, high quality)
     */
    @Bean
    public EmbeddingModel embeddingModel() {
        log.info("Initializing OpenAI embedding model: {}", embeddingModelName);
        return OpenAiEmbeddingModel.builder()
            .apiKey(openAiApiKey)
            .modelName(embeddingModelName)
            .build();
    }

    /**
     * PgVector embedding store — PostgreSQL with pgvector extension
     * Stores and retrieves product embeddings for similarity search
     */
    @Bean
    public EmbeddingStore<Product> embeddingStore() {
        // Parse JDBC URL to extract host, port, database
        // Format: jdbc:postgresql://host:port/dbname
        String url = datasourceUrl.replace("jdbc:postgresql://", "");
        String[] parts = url.split("/");
        String[] hostPort = parts[0].split(":");

        String host = hostPort[0];
        int port = hostPort.length > 1 ? Integer.parseInt(hostPort[1]) : 5432;
        String database = parts[1].split("\\?")[0];

        log.info("Connecting pgvector store to: {}:{}/{}", host, port, database);

        return PgVectorEmbeddingStore.builder()
            .host(host)
            .port(port)
            .database(database)
            .user(datasourceUsername)
            .password(datasourcePassword)
            .table("product_embeddings")
            .dimension(1536)             // OpenAI ada-002 embedding dimension
            .createTable(true)           // Auto-create table if not exists
            .build();
    }
}
