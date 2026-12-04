package com.sysprotect.receitasmedicas.event;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

import com.sysprotect.receitasmedicas.dto.response.IaResultadoResponseDto;
import com.sysprotect.receitasmedicas.service.IaProcessamentoService;
import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
@DisplayName("Testes do listener de resposta da IA")
class IaResultadoListenerTest {

    @Mock
    private IaProcessamentoService processamentoService;
    @InjectMocks
    private IaResultadoListener listener;

    @Test
    @DisplayName("Encaminha a resposta para persistência")
    void encaminhaRespostaParaServico() {
        IaResultadoResponseDto resultado = novoResultado(UUID.randomUUID());

        listener.receber(resultado);

        verify(processamentoService).processarResultado(resultado);
    }

    @Test
    @DisplayName("Registra falha de persistência e propaga a exceção")
    void registraFalhaQuandoPersistenciaFalha() {
        IaResultadoResponseDto resultado = novoResultado(UUID.randomUUID());
        RuntimeException failure = new IllegalStateException("falha simulada");
        doThrow(failure).when(processamentoService).processarResultado(resultado);

        assertThatThrownBy(() -> listener.receber(resultado)).isSameAs(failure);

        verify(processamentoService).registrarFalha(
                resultado.sguid(),
                "Falha ao persistir a resposta da IA (IllegalStateException).");
    }

    @Test
    @DisplayName("Não registra falha quando a resposta não tem SGUID")
    void naoRegistraFalhaSemSguid() {
        IaResultadoResponseDto resultado = novoResultado(null);
        RuntimeException failure = new IllegalArgumentException("resposta inválida");
        doThrow(failure).when(processamentoService).processarResultado(resultado);

        assertThatThrownBy(() -> listener.receber(resultado)).isSameAs(failure);

        verify(processamentoService, never()).registrarFalha(any(), anyString());
    }

    @Test
    @DisplayName("Propaga falha do serviço sem resposta")
    void propagaFalhaQuandoRespostaEhNula() {
        RuntimeException failure = new IllegalArgumentException("resposta ausente");
        doThrow(failure).when(processamentoService).processarResultado(null);

        assertThatThrownBy(() -> listener.receber(null)).isSameAs(failure);

        verify(processamentoService, never()).registrarFalha(any(), anyString());
    }

    private IaResultadoResponseDto novoResultado(UUID sguid) {
        return new IaResultadoResponseDto(
                sguid, UUID.randomUUID(), "REC-001",
                "NORMAL", false, BigDecimal.ZERO, List.of(), "Sem inconsistências");
    }
}
