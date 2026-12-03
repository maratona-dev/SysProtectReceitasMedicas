package com.sysprotect.receitasmedicas.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import com.sysprotect.receitasmedicas.dto.request.IaProcessamentoRequestDto;
import com.sysprotect.receitasmedicas.service.IaProcessamentoService;

@ExtendWith(MockitoExtension.class)
@DisplayName("Testes do IaProcessamentoController")
class IaProcessamentoControllerTest {

    @Mock
    private IaProcessamentoService iaProcessamentoService;

    @InjectMocks
    private IaProcessamentoController controller;

    @Test
    @DisplayName("Deve aceitar solicitação e retornar identificador")
    void deveAceitarSolicitacaoDeProcessamento() {
        // Arrange
        IaProcessamentoRequestDto request = new IaProcessamentoRequestDto(
                null, UUID.randomUUID(), "REC-001", "hash", null, null, null,
                true, true, null, null, null, null, null, null, null, null,
                null, true, null, null, null, List.of()
        );
        UUID sguid = UUID.randomUUID();
        when(iaProcessamentoService.enviarParaProcessamento(request)).thenReturn(sguid);

        // Act
        ResponseEntity<UUID> resposta = controller.processar(request);

        // Assert
        assertThat(resposta.getStatusCode()).isEqualTo(HttpStatus.ACCEPTED);
        assertThat(resposta.getBody()).isEqualTo(sguid);
        verify(iaProcessamentoService).enviarParaProcessamento(request);
    }
}
