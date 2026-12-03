package com.sysprotect.receitasmedicas.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.time.LocalDateTime;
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
class IaProcessamentoControllerTest {

    @Mock
    private IaProcessamentoService iaProcessamentoService;

    @InjectMocks
    private IaProcessamentoController iaProcessamentoController;

    @Test
    @DisplayName("deve retornar HTTP 202 Accepted com sguid gerado")
    void deveRetornarAcceptedComSguid() {
        UUID sguidEsperado = UUID.randomUUID();
        IaProcessamentoRequestDto request = new IaProcessamentoRequestDto(
                null,
                UUID.randomUUID(),
                "CE-03185629-A",
                "hash-123",
                LocalDateTime.now(),
                LocalDate.now().plusDays(30),
                "assinatura",
                true,
                true,
                UUID.randomUUID(),
                "Paciente",
                "12345678901",
                LocalDate.of(1990, 1, 1),
                UUID.randomUUID(),
                "Medico",
                "1234",
                "CE",
                "Clinica",
                true,
                UUID.randomUUID(),
                "UG-001",
                "Sobral",
                List.of()
        );

        when(iaProcessamentoService.enviarParaProcessamento(request)).thenReturn(sguidEsperado);

        ResponseEntity<UUID> response = iaProcessamentoController.processar(request);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.ACCEPTED);
        assertThat(response.getBody()).isEqualTo(sguidEsperado);
        verify(iaProcessamentoService).enviarParaProcessamento(request);
    }
}
