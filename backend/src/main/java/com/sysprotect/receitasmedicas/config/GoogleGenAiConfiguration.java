package com.sysprotect.receitasmedicas.config;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.google.genai.Client;
import com.sysprotect.receitasmedicas.service.GoogleGenAiAnalysisService;

@Configuration
@ConditionalOnProperty(
        prefix = "google.genai",
        name = "enabled",
        havingValue = "true"
)
@EnableConfigurationProperties(GoogleGenAiProperties.class)
public class GoogleGenAiConfiguration {

    @Bean(destroyMethod = "close")
    Client googleGenAiClient(GoogleGenAiProperties properties) {

        String apiKey = properties.getApiKey();

        if (apiKey == null || apiKey.isBlank()) {
            throw new IllegalStateException(
                    "A propriedade google.genai.api-key não está configurada."
            );
        }

        return Client.builder()
                .apiKey(apiKey.trim())
                .build();
    }

    @Bean
    GoogleGenAiAnalysisService googleGenAiAnalysisService(
            Client client,
            GoogleGenAiProperties properties
    ) {

        return new GoogleGenAiAnalysisService(client, properties);
    }
}