package com.sysprotect.receitasmedicas.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.amqp.rabbit.core.RabbitTemplate;

import com.sysprotect.receitasmedicas.config.RabbitMQConfig;
import com.sysprotect.receitasmedicas.dto.request.IaProcessamentoRequestDto;

@ExtendWith(MockitoExtension.class)
@DisplayName("Testes do IaProcessamentoService")
class IaProcessamentoServiceTest {

    @Mock
    private RabbitTemplate rabbitTemplate;

    @InjectMocks
    private IaProcessamentoService service;

    @Test
    @DisplayName("Deve enviar solicitação com identificador informado")
    void deveEnviarSolicitacaoComSguidInformado() {
        // Arrange
        UUID sguid = UUID.randomUUID();
        IaProcessamentoRequestDto request = novaSolicitacao(sguid);
        ArgumentCaptor<IaProcessamentoRequestDto> mensagemCaptor =
                ArgumentCaptor.forClass(IaProcessamentoRequestDto.class);

        // Act
        UUID resultado = service.enviarParaProcessamento(request);

        // Assert
        assertThat(resultado).isEqualTo(sguid);
        verify(rabbitTemplate).convertAndSend(
                eq(RabbitMQConfig.EXCHANGE_IA),
                eq(RabbitMQConfig.ROUTING_KEY_PROCESSAMENTO),
                mensagemCaptor.capture()
        );
        assertThat(mensagemCaptor.getValue()).isEqualTo(request);
    }

    @Test
    @DisplayName("Deve gerar identificador quando a solicitação não informar um")
    void deveGerarSguidQuandoNaoInformado() {
        // Arrange
        IaProcessamentoRequestDto request = novaSolicitacao(null);
        ArgumentCaptor<IaProcessamentoRequestDto> mensagemCaptor =
                ArgumentCaptor.forClass(IaProcessamentoRequestDto.class);

        // Act
        UUID resultado = service.enviarParaProcessamento(request);

        // Assert
        assertThat(resultado).isNotNull();
        verify(rabbitTemplate).convertAndSend(
                eq(RabbitMQConfig.EXCHANGE_IA),
                eq(RabbitMQConfig.ROUTING_KEY_PROCESSAMENTO),
                mensagemCaptor.capture()
        );
        assertThat(mensagemCaptor.getValue().sguid()).isEqualTo(resultado);
        assertThat(mensagemCaptor.getValue().receitaId()).isEqualTo(request.receitaId());
        assertThat(mensagemCaptor.getValue().medicamentos()).isEqualTo(request.medicamentos());
    }

    private IaProcessamentoRequestDto novaSolicitacao(UUID sguid) {
        return new IaProcessamentoRequestDto(
                sguid,
                UUID.randomUUID(),
                "REC-2026-001",
                "hash-001",
                LocalDateTime.of(2026, 1, 1, 10, 0),
                LocalDate.of(2026, 2, 1),
                "assinatura",
                true,
                true,
                UUID.randomUUID(),
                "Paciente",
                "12345678901",
                LocalDate.of(1990, 1, 1),
                UUID.randomUUID(),
                "Médico",
                "12345",
                "SP",
                "Clínica",
                true,
                UUID.randomUUID(),
                "UG-001",
                "Unidade de Teste",
                List.of()
        );
    }
}
