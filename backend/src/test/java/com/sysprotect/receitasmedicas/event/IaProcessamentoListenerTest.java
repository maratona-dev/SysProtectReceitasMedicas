package com.sysprotect.receitasmedicas.event;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.doThrow;

import com.sysprotect.receitasmedicas.dto.request.IaProcessamentoRequestDto;
import com.sysprotect.receitasmedicas.dto.response.IaResultadoResponseDto;
import com.sysprotect.receitasmedicas.service.GeminiFraudAnalysisService;
import com.sysprotect.receitasmedicas.service.IaProcessamentoService;
import java.math.BigDecimal;
import java.util.UUID;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
@DisplayName("Testes do listener de processamento de IA")
class IaProcessamentoListenerTest {

    @Mock
    private GeminiFraudAnalysisService analiseService;
    @Mock
    private IaProcessamentoService processamentoService;
    @InjectMocks
    private IaProcessamentoListener listener;

    @Test
    @DisplayName("Analisa e publica a resposta correlacionada")
    void analisaSolicitacaoEPublicaResposta() {
        IaProcessamentoRequestDto request = novaSolicitacao();
        IaResultadoResponseDto resultado = new IaResultadoResponseDto(
                request.sguid(), request.receitaId(), request.codigoReceita(),
                "NORMAL", false, BigDecimal.ZERO, java.util.List.of(), "Sem inconsistências");
        when(processamentoService.marcarComoProcessando(request.sguid())).thenReturn(true);
        when(analiseService.analisar(request)).thenReturn(resultado);

        listener.receber(request);

        verify(processamentoService).publicarResultado(resultado);
    }

    @Test
    @DisplayName("Ignora solicitação que já foi concluída")
    void ignoraDuplicataConcluida() {
        IaProcessamentoRequestDto request = novaSolicitacao();
        when(processamentoService.marcarComoProcessando(request.sguid())).thenReturn(false);

        listener.receber(request);

        verify(analiseService, never()).analisar(request);
        verify(processamentoService, never()).publicarResultado(
                org.mockito.ArgumentMatchers.any(IaResultadoResponseDto.class));
    }

    @Test
    @DisplayName("Registra falha e permite retry quando o Gemini falha")
    void registraFalhaEPropagaExcecao() {
        IaProcessamentoRequestDto request = novaSolicitacao();
        when(processamentoService.marcarComoProcessando(request.sguid())).thenReturn(true);
        when(analiseService.analisar(request)).thenThrow(new IllegalStateException("falha simulada"));

        assertThatThrownBy(() -> listener.receber(request))
                .isInstanceOf(IllegalStateException.class);

        verify(processamentoService).registrarFalha(
                request.sguid(), "Falha na análise da receita (IllegalStateException).");
    }

    @Test
    @DisplayName("Rejeita mensagem nula")
    void rejeitaMensagemNula() {
        assertThatThrownBy(() -> listener.receber(null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("A mensagem de processamento precisa conter sguid.");

        verifyNoInteractions(analiseService, processamentoService);
    }

    @Test
    @DisplayName("Rejeita mensagem sem SGUID")
    void rejeitaMensagemSemSguid() {
        IaProcessamentoRequestDto request = novaSolicitacao(null);

        assertThatThrownBy(() -> listener.receber(request))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("A mensagem de processamento precisa conter sguid.");

        verifyNoInteractions(analiseService, processamentoService);
    }

    @Test
    @DisplayName("Registra falha e propaga erro ao publicar a resposta")
    void registraFalhaQuandoPublicacaoFalha() {
        IaProcessamentoRequestDto request = novaSolicitacao();
        IaResultadoResponseDto resultado = new IaResultadoResponseDto(
                request.sguid(), request.receitaId(), request.codigoReceita(),
                "NORMAL", false, BigDecimal.ZERO, java.util.List.of(), "Sem inconsistências");
        RuntimeException failure = new IllegalStateException("falha ao publicar");
        when(processamentoService.marcarComoProcessando(request.sguid())).thenReturn(true);
        when(analiseService.analisar(request)).thenReturn(resultado);
        doThrow(failure).when(processamentoService).publicarResultado(resultado);

        assertThatThrownBy(() -> listener.receber(request)).isSameAs(failure);

        verify(processamentoService).registrarFalha(
                request.sguid(), "Falha na análise da receita (IllegalStateException).");
    }

    private IaProcessamentoRequestDto novaSolicitacao() {
        return novaSolicitacao(UUID.randomUUID());
    }

    private IaProcessamentoRequestDto novaSolicitacao(UUID sguid) {
        return new IaProcessamentoRequestDto(
                sguid, UUID.randomUUID(), "REC-IA-001",
                null, null, null, null, null, null, null,
                null, null, null, null, null, null, null, null,
                null, null, null, null, null);
    }
}
