package com.sysprotect.receitasmedicas.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;

import java.math.BigDecimal;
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
class IaProcessamentoServiceTest {

    @Mock
    private RabbitTemplate rabbitTemplate;

    @InjectMocks
    private IaProcessamentoService iaProcessamentoService;

    @Test
    @DisplayName("deve gerar sguid quando nao informado e publicar mensagem no RabbitMQ")
    void deveGerarSguidEPublicarMensagemQuandoSguidNulo() {
        IaProcessamentoRequestDto request = criarRequisicao(null);

        UUID sguidRetornado = iaProcessamentoService.enviarParaProcessamento(request);

        ArgumentCaptor<IaProcessamentoRequestDto> captor =
                ArgumentCaptor.forClass(IaProcessamentoRequestDto.class);
        verify(rabbitTemplate).convertAndSend(
                eq(RabbitMQConfig.EXCHANGE_IA),
                eq(RabbitMQConfig.ROUTING_KEY_PROCESSAMENTO),
                captor.capture()
        );

        assertThat(sguidRetornado).isNotNull();
        assertThat(captor.getValue().sguid()).isEqualTo(sguidRetornado);
        assertThat(captor.getValue().codigoReceita()).isEqualTo("CE-03185629-A");
    }

    @Test
    @DisplayName("deve preservar sguid informado ao publicar mensagem no RabbitMQ")
    void devePreservarSguidInformadoAoPublicarMensagem() {
        UUID sguidInformado = UUID.randomUUID();
        IaProcessamentoRequestDto request = criarRequisicao(sguidInformado);

        UUID sguidRetornado = iaProcessamentoService.enviarParaProcessamento(request);

        verify(rabbitTemplate).convertAndSend(
                eq(RabbitMQConfig.EXCHANGE_IA),
                eq(RabbitMQConfig.ROUTING_KEY_PROCESSAMENTO),
                eq(request)
        );
        assertThat(sguidRetornado).isEqualTo(sguidInformado);
    }

    private IaProcessamentoRequestDto criarRequisicao(UUID sguid) {
        return new IaProcessamentoRequestDto(
                sguid,
                UUID.randomUUID(),
                "CE-03185629-A",
                "hash-123",
                LocalDateTime.now(),
                LocalDate.now().plusDays(30),
                "assinatura",
                true,
                true,
                UUID.randomUUID(),
                "Paciente Teste",
                "12345678901",
                LocalDate.of(1990, 1, 1),
                UUID.randomUUID(),
                "Medico Teste",
                "1234",
                "CE",
                "Clinica",
                true,
                UUID.randomUUID(),
                "UG-001",
                "Sobral",
                List.of(new IaProcessamentoRequestDto.MedicamentoDto(
                        UUID.randomUUID(),
                        "Ritalina",
                        "123456",
                        "Metilfenidato",
                        BigDecimal.valueOf(60),
                        "mg",
                        true,
                        BigDecimal.valueOf(10),
                        1,
                        "1x ao dia"
                ))
        );
    }
}
