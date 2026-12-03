package com.sysprotect.receitasmedicas.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.google.genai.gaos.models.interactions.Interaction;
import com.google.genai.gaos.models.operations.CreateInteractionRequestBody;

class GoogleGenAiInteractionClientTest {

    private GoogleGenAiInteractionClient interactionClient;

    private CreateInteractionRequestBody request;

    private Interaction interaction;

    @BeforeEach
    void setUp() {
        request = mock(CreateInteractionRequestBody.class);
        interaction = mock(Interaction.class);
    }

    @Test
    void devePermitirImplementacaoComoExpressaoLambda() {
        // Arrange
        interactionClient = requisicao -> Optional.of(interaction);

        // Act
        Optional<Interaction> resultado = interactionClient.create(request);

        // Assert
        assertThat(resultado).isPresent().contains(interaction);
    }

    @Test
    void devePermitirRetornoDeInteracaoVazia() {
        // Arrange
        interactionClient = requisicao -> Optional.empty();

        // Act
        Optional<Interaction> resultado = interactionClient.create(request);

        // Assert
        assertThat(resultado).isEmpty();
    }

    @Test
    void deveReceberARequisicaoInformada() {
        // Arrange
        interactionClient = requisicao -> {
            assertThat(requisicao).isSameAs(request);
            return Optional.of(interaction);
        };

        // Act
        Optional<Interaction> resultado = interactionClient.create(request);

        // Assert
        assertThat(resultado).contains(interaction);
    }

    @Test
    void devePermitirDelegarChamadaParaUmClienteMockado() {
        // Arrange
        GoogleGenAiInteractionClient clientMock = mock(GoogleGenAiInteractionClient.class);

        when(clientMock.create(request)).thenReturn(Optional.of(interaction));

        // Act
        Optional<Interaction> resultado = clientMock.create(request);

        // Assert
        assertThat(resultado).contains(interaction);
        verify(clientMock).create(request);
    }

    @Test
    void devePermitirRetornoNuloQuandoImplementacaoNaoRespeitarContrato() {
        // Arrange
        interactionClient = requisicao -> null;

        // Act
        Optional<Interaction> resultado = interactionClient.create(request);

        // Assert
        assertThat(resultado).isNull();
    }
}