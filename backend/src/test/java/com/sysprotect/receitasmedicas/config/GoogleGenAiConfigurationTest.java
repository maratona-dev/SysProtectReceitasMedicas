package com.sysprotect.receitasmedicas.config;

import com.google.genai.Client;
import com.sysprotect.receitasmedicas.service.GoogleGenAiAnalysisService;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;

import static org.assertj.core.api.Assertions.assertThat;

class GoogleGenAiConfigurationTest {

    private final ApplicationContextRunner contextRunner =
            new ApplicationContextRunner()
                    .withUserConfiguration(GoogleGenAiConfiguration.class);

    @Test
    void naoDeveRegistrarBeansQuandoIntegracaoEstiverDesabilitada() {

        // Arrange & Act
        contextRunner
                .withPropertyValues("google.genai.enabled=false")
                .run(context -> {

                    // Assert
                    assertThat(context).hasNotFailed();
                    assertThat(context).doesNotHaveBean(Client.class);
                    assertThat(context)
                            .doesNotHaveBean(GoogleGenAiAnalysisService.class);
                    assertThat(context)
                            .doesNotHaveBean(GoogleGenAiProperties.class);
                });
    }

    @Test
    void naoDeveRegistrarBeansQuandoPropriedadeEstiverAusente() {

        // Arrange & Act
        contextRunner.run(context -> {

            // Assert
            assertThat(context).hasNotFailed();
            assertThat(context).doesNotHaveBean(Client.class);
            assertThat(context)
                    .doesNotHaveBean(GoogleGenAiAnalysisService.class);
            assertThat(context)
                    .doesNotHaveBean(GoogleGenAiProperties.class);
        });
    }

    @Test
    void deveRegistrarBeansQuandoIntegracaoEstiverHabilitada() {

        // Arrange & Act
        contextRunner
                .withPropertyValues(
                        "google.genai.enabled=true",
                        "google.genai.api-key=test-api-key",
                        "google.genai.model=gemini-test"
                )
                .run(context -> {

                    // Assert
                    assertThat(context).hasNotFailed();
                    assertThat(context).hasSingleBean(Client.class);
                    assertThat(context)
                            .hasSingleBean(GoogleGenAiAnalysisService.class);
                    assertThat(context)
                            .hasSingleBean(GoogleGenAiProperties.class);

                    GoogleGenAiProperties properties =
                            context.getBean(GoogleGenAiProperties.class);

                    assertThat(properties.isEnabled()).isTrue();
                    assertThat(properties.getApiKey())
                            .isEqualTo("test-api-key");
                    assertThat(properties.getModel())
                            .isEqualTo("gemini-test");
                });
    }

    @Test
    void deveFalharQuandoApiKeyNaoEstiverConfigurada() {

        // Arrange & Act
        contextRunner
                .withPropertyValues("google.genai.enabled=true")
                .run(context -> {

                    // Assert
                    assertThat(context).hasFailed();
                    assertThat(context.getStartupFailure())
                            .hasRootCauseInstanceOf(IllegalStateException.class);
                });
    }

    @Test
    void deveFalharQuandoApiKeyEstiverVazia() {

        // Arrange & Act
        contextRunner
                .withPropertyValues(
                        "google.genai.enabled=true",
                        "google.genai.api-key=   "
                )
                .run(context -> {

                    // Assert
                    assertThat(context).hasFailed();
                    assertThat(context.getStartupFailure())
                            .hasRootCauseInstanceOf(IllegalStateException.class);
                });
    }
}