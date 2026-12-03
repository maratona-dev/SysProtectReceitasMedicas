package com.sysprotect.receitasmedicas.config;

import com.google.genai.Client;
import com.sysprotect.receitasmedicas.service.GoogleGenAiAnalysisService;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableConfigurationProperties(GoogleGenAiProperties.class)
public class GoogleGenAiConfiguration {

    @Bean(destroyMethod = "close")
    @ConditionalOnProperty(prefix = "google.genai", name = "enabled", havingValue = "true")
    Client googleGenAiClient(GoogleGenAiProperties properties) {
        if (properties.getApiKey() == null || properties.getApiKey().isBlank()) {
            throw new IllegalStateException("GOOGLE_API_KEY deve ser configurada quando Google GenAI está habilitado.");
        }
        return Client.builder().apiKey(properties.getApiKey()).build();
    }

    @Bean
    @ConditionalOnProperty(prefix = "google.genai", name = "enabled", havingValue = "true")
    GoogleGenAiAnalysisService googleGenAiAnalysisService(Client client, GoogleGenAiProperties properties) {
        return new GoogleGenAiAnalysisService(client, properties);
    }
}
