package com.sysprotect.receitasmedicas.service;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.sysprotect.receitasmedicas.dto.request.IaProcessamentoRequestDto;
import com.sysprotect.receitasmedicas.dto.response.IaResultadoResponseDto;

@DisplayName("Testes do IaProcessamentoService2")
class IaProcessamentoService2Test {

    private final IaProcessamentoService2 service = new IaProcessamentoService2();

    @Test
    @DisplayName("Deve retornar resultado normal quando os dados são válidos")
    void deveProcessarReceitaValida() {
        // Arrange
        IaProcessamentoRequestDto request = novaSolicitacao(true, true);

        // Act
        IaResultadoResponseDto resultado = service.processar(request);

        // Assert
        assertThat(resultado.sguid()).isEqualTo(request.sguid());
        assertThat(resultado.receitaId()).isEqualTo(request.receitaId());
        assertThat(resultado.status()).isEqualTo("NORMAL");
        assertThat(resultado.fraude()).isFalse();
        assertThat(resultado.confianca()).isEqualByComparingTo(new BigDecimal("0.95"));
        assertThat(resultado.fraudes()).isEmpty();
        assertThat(resultado.mensagem()).isEqualTo("Receita processada com sucesso");
    }

    @Test
    @DisplayName("Deve sinalizar fraude quando a assinatura é inválida")
    void deveSinalizarAssinaturaInvalida() {
        // Arrange
        IaProcessamentoRequestDto request = novaSolicitacao(false, true);

        // Act
        IaResultadoResponseDto resultado = service.processar(request);

        // Assert
        assertThat(resultado.status()).isEqualTo("FRAUDE");
        assertThat(resultado.fraude()).isTrue();
        assertThat(resultado.confianca()).isEqualByComparingTo(new BigDecimal("0.99"));
        assertThat(resultado.mensagem()).isEqualTo("Assinatura da receita inválida");
    }

    @Test
    @DisplayName("Deve sinalizar fraude quando a receita está vencida")
    void deveSinalizarReceitaForaDaValidade() {
        // Arrange
        IaProcessamentoRequestDto request = novaSolicitacao(true, false);

        // Act
        IaResultadoResponseDto resultado = service.processar(request);

        // Assert
        assertThat(resultado.status()).isEqualTo("FRAUDE");
        assertThat(resultado.fraude()).isTrue();
        assertThat(resultado.confianca()).isEqualByComparingTo(new BigDecimal("0.99"));
        assertThat(resultado.mensagem()).isEqualTo("Receita fora da validade");
    }

    @Test
    @DisplayName("Deve priorizar validade quando assinatura e validade são inválidas")
    void devePriorizarValidadeQuandoAmbasSaoInvalidas() {
        // Arrange
        IaProcessamentoRequestDto request = novaSolicitacao(false, false);

        // Act
        IaResultadoResponseDto resultado = service.processar(request);

        // Assert
        assertThat(resultado.fraude()).isTrue();
        assertThat(resultado.mensagem()).isEqualTo("Receita fora da validade");
    }

    private IaProcessamentoRequestDto novaSolicitacao(boolean assinaturaValida, boolean validadeOk) {
        return new IaProcessamentoRequestDto(
                UUID.randomUUID(),
                UUID.randomUUID(),
                "REC-2026-002",
                "hash-002",
                LocalDateTime.of(2026, 1, 1, 10, 0),
                LocalDate.of(2026, 2, 1),
                "assinatura",
                assinaturaValida,
                validadeOk,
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
