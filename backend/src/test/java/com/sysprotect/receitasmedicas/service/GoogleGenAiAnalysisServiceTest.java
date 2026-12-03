package com.sysprotect.receitasmedicas.service;

import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.google.genai.Client;
import com.sysprotect.receitasmedicas.config.GoogleGenAiProperties;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("Testes do GoogleGenAiAnalysisService")
class GoogleGenAiAnalysisServiceTest {

    @Test
    @DisplayName("Rejeita texto OCR vazio sem chamar a API Gemini")
    void rejeitaTextoOcrVazio() {
        // Arrange
        GoogleGenAiProperties properties = new GoogleGenAiProperties();
        GoogleGenAiAnalysisService service = new GoogleGenAiAnalysisService(
                Client.builder().apiKey("test-key").build(), properties);

        // Act & Assert
        assertThatThrownBy(() -> service.analisarTextoReceita(" "))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("não pode estar vazio");
    }
}
