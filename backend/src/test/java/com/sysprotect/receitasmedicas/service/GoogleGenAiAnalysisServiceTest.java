
package com.sysprotect.receitasmedicas.service;

import java.util.Optional;
import java.util.Base64;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.google.genai.gaos.models.interactions.Interaction;
import com.google.genai.gaos.models.interactions.ImageContent;
import com.google.genai.gaos.models.operations.CreateInteractionRequestBody;
import com.sysprotect.receitasmedicas.config.GoogleGenAiProperties;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class GoogleGenAiAnalysisServiceTest {

    private static final String TEXTO_OCR =
            "Paciente: João Silva. Medicamento: Paracetamol 500mg.";

    private static final String RESPOSTA_GEMINI =
            """
            {
                "dados_identificados": {
                    "paciente": "João Silva",
                    "medicamento": "Paracetamol 500mg"
                },
                "inconsistencias": [],
                "confianca_leitura": 0.98,
                "observacao": "Revisão humana necessária."
            }
            """;

    @Mock
    private GoogleGenAiInteractionClient interactionClient;

    @Mock
    private Interaction interaction;

    private GoogleGenAiProperties properties;

    private GoogleGenAiAnalysisService service;

    @BeforeEach
    void setUp() {
        // Arrange
        properties = new GoogleGenAiProperties();
        properties.setEnabled(true);
        properties.setModel("gemini-test");

        service = new GoogleGenAiAnalysisService(
                interactionClient,
                properties
        );
    }

    @Test
    void deveAnalisarReceitaComSucesso() {
        // Arrange
        when(interactionClient.create(any()))
                .thenReturn(Optional.of(interaction));

        when(interaction.outputText())
                .thenReturn(Optional.of(RESPOSTA_GEMINI));

        // Act
        String resultado = service.analisarTextoReceita(TEXTO_OCR);

        // Assert
        assertThat(resultado).isEqualTo(RESPOSTA_GEMINI);

        verify(interactionClient).create(any());
        verify(interaction).outputText();
    }

    @Test
    void deveEnviarRequisicaoAoGemini() {
        // Arrange
        when(interactionClient.create(any()))
                .thenReturn(Optional.of(interaction));

        when(interaction.outputText())
                .thenReturn(Optional.of(RESPOSTA_GEMINI));

        ArgumentCaptor<CreateInteractionRequestBody> captor =
                ArgumentCaptor.forClass(CreateInteractionRequestBody.class);

        // Act
        service.analisarTextoReceita(TEXTO_OCR);

        // Assert
        verify(interactionClient).create(captor.capture());

        assertThat(captor.getValue()).isNotNull();
        assertThat(captor.getValue().createModelInteraction().orElseThrow()
                .responseMimeType()).contains("application/json");
    }

    @Test
    void deveEnviarImagemInlineComTextoDeContexto() {
        when(interactionClient.create(any())).thenReturn(Optional.of(interaction));
        when(interaction.outputText()).thenReturn(Optional.of("{\"fraude\":false}"));
        byte[] image = {4, 5, 6};
        ArgumentCaptor<CreateInteractionRequestBody> captor =
                ArgumentCaptor.forClass(CreateInteractionRequestBody.class);

        service.analisarImagemReceita("{\"ocr\":\"texto\"}", image, "image/png");

        verify(interactionClient).create(captor.capture());
        var input = captor.getValue().createModelInteraction().orElseThrow()
                .input().orElseThrow().arrayOfContent().orElseThrow();
        assertThat(input).hasSize(2);
        assertThat(input).anySatisfy(content -> {
            assertThat(content).isInstanceOf(ImageContent.class);
            assertThat(((ImageContent) content).data())
                    .contains(Base64.getEncoder().encodeToString(image));
        });
        assertThat(input).anySatisfy(content -> assertThat(content.type()).isEqualTo("text"));
    }

    @Test
    void deveLancarExcecaoQuandoTextoOcrForNulo() {
        // Arrange
        String textoOcr = null;

        // Act & Assert
        assertThatThrownBy(() -> service.analisarTextoReceita(textoOcr))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("O texto OCR da receita não pode estar vazio.");

        verify(interactionClient, never()).create(any());
    }

    @Test
    void deveLancarExcecaoQuandoTextoOcrEstiverVazio() {
        // Arrange
        String textoOcr = "";

        // Act & Assert
        assertThatThrownBy(() -> service.analisarTextoReceita(textoOcr))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("O texto OCR da receita não pode estar vazio.");

        verify(interactionClient, never()).create(any());
    }

    @Test
    void deveLancarExcecaoQuandoTextoOcrContiverSomenteEspacos() {
        // Arrange
        String textoOcr = "   ";

        // Act & Assert
        assertThatThrownBy(() -> service.analisarTextoReceita(textoOcr))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("O texto OCR da receita não pode estar vazio.");

        verify(interactionClient, never()).create(any());
    }

    @Test
    void deveLancarExcecaoQuandoGeminiNaoRetornarInteracao() {
        // Arrange
        when(interactionClient.create(any()))
                .thenReturn(Optional.empty());

        // Act & Assert
        assertThatThrownBy(() -> service.analisarTextoReceita(TEXTO_OCR))
                .isInstanceOf(IllegalStateException.class)
                .hasMessage("Gemini não retornou uma interação.");

        verify(interactionClient).create(any());
    }

    @Test
    void deveLancarExcecaoQuandoGeminiNaoRetornarTexto() {
        // Arrange
        when(interactionClient.create(any()))
                .thenReturn(Optional.of(interaction));

        when(interaction.outputText())
                .thenReturn(Optional.empty());

        // Act & Assert
        assertThatThrownBy(() -> service.analisarTextoReceita(TEXTO_OCR))
                .isInstanceOf(IllegalStateException.class)
                .hasMessage("Gemini não retornou texto para a receita.");

        verify(interaction).outputText();
    }

    @Test
    void deveLancarExcecaoQuandoGeminiRetornarTextoVazio() {
        // Arrange
        when(interactionClient.create(any()))
                .thenReturn(Optional.of(interaction));

        when(interaction.outputText())
                .thenReturn(Optional.of(""));

        // Act & Assert
        assertThatThrownBy(() -> service.analisarTextoReceita(TEXTO_OCR))
                .isInstanceOf(IllegalStateException.class)
                .hasMessage("Gemini não retornou texto para a receita.");
    }

    @Test
    void deveLancarExcecaoQuandoGeminiRetornarSomenteEspacos() {
        // Arrange
        when(interactionClient.create(any()))
                .thenReturn(Optional.of(interaction));

        when(interaction.outputText())
                .thenReturn(Optional.of("   "));

        // Act & Assert
        assertThatThrownBy(() -> service.analisarTextoReceita(TEXTO_OCR))
                .isInstanceOf(IllegalStateException.class)
                .hasMessage("Gemini não retornou texto para a receita.");
    }

    @Test
    void deveLancarExcecaoQuandoModeloNaoEstiverConfigurado() {
        // Arrange
        properties.setModel(" ");

        // Act & Assert
        assertThatThrownBy(() -> service.analisarTextoReceita(TEXTO_OCR))
                .isInstanceOf(IllegalStateException.class)
                .hasMessage("O modelo Google GenAI não foi configurado.");

        verify(interactionClient, never()).create(any());
    }
}