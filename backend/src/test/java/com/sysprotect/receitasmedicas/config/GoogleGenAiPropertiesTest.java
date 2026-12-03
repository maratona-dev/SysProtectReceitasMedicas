
package com.sysprotect.receitasmedicas.config;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class GoogleGenAiPropertiesTest {

    @Test
    void deveCriarConfiguracaoComValoresPadrao() {
        // Arrange
        GoogleGenAiProperties properties = new GoogleGenAiProperties();

        // Act & Assert
        assertThat(properties.isEnabled()).isFalse();
        assertThat(properties.getApiKey()).isNull();
        assertThat(properties.getModel()).isEqualTo("gemini-4-hydrogen");
    }

    @Test
    void deveConfigurarPropriedadesCorretamente() {
        // Arrange
        GoogleGenAiProperties properties = new GoogleGenAiProperties();

        // Act
        properties.setEnabled(true);
        properties.setApiKey("test-api-key");
        properties.setModel("gemini-test");

        // Assert
        assertThat(properties.isEnabled()).isTrue();
        assertThat(properties.getApiKey()).isEqualTo("test-api-key");
        assertThat(properties.getModel()).isEqualTo("gemini-test");
    }

    @Test
    void devePermitirDesabilitarIntegracao() {
        // Arrange
        GoogleGenAiProperties properties = new GoogleGenAiProperties();
        properties.setEnabled(true);

        // Act
        properties.setEnabled(false);

        // Assert
        assertThat(properties.isEnabled()).isFalse();
    }
}
