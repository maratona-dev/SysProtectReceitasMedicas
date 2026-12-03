package com.sysprotect.receitasmedicas.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.sysprotect.receitasmedicas.dto.response.IaResultadoResponseDto;
import com.sysprotect.receitasmedicas.enums.CategoriaFraude;
import com.sysprotect.receitasmedicas.enums.SituacaoAnalise;
import com.sysprotect.receitasmedicas.model.Fraude;
import com.sysprotect.receitasmedicas.model.Receita;
import com.sysprotect.receitasmedicas.model.TipoFraude;
import com.sysprotect.receitasmedicas.repository.FraudeRepository;
import com.sysprotect.receitasmedicas.repository.ReceitaRepository;
import com.sysprotect.receitasmedicas.repository.TipoFraudeRepository;

@ExtendWith(MockitoExtension.class)
class IaResultadoConsumerTest {

    @Mock
    private ReceitaRepository receitaRepository;

    @Mock
    private FraudeRepository fraudeRepository;

    @Mock
    private TipoFraudeRepository tipoFraudeRepository;

    @InjectMocks
    private IaResultadoConsumer consumer;

    @Test
    @DisplayName("deve ignorar mensagem nula ou sem receitaId")
    void deveIgnorarMensagemSemReceitaId() {
        consumer.consumirResultado(null);
        consumer.consumirResultado(new IaResultadoResponseDto(
                UUID.randomUUID(), null, "CE-1", "NORMAL", false, BigDecimal.ONE, List.of(), "ok"));

        verify(receitaRepository, never()).findById(any());
    }

    @Test
    @DisplayName("deve ignorar mensagem quando receita nao encontrada")
    void deveIgnorarQuandoReceitaNaoEncontrada() {
        UUID receitaId = UUID.randomUUID();
        when(receitaRepository.findById(receitaId)).thenReturn(Optional.empty());

        consumer.consumirResultado(new IaResultadoResponseDto(
                UUID.randomUUID(), receitaId, "CE-1", "FRAUDE", true, BigDecimal.ONE, List.of(), "fraude"));

        verify(receitaRepository, never()).save(any());
    }

    @Test
    @DisplayName("deve registrar novas fraudes da IA e atualizar situacao da receita")
    void deveRegistrarNovasFraudesEAtualizarSituacao() {
        UUID receitaId = UUID.randomUUID();
        Receita receita = new Receita();
        receita.setId(receitaId);
        receita.setSituacaoAnalise(SituacaoAnalise.NORMAL.getCodigo());

        TipoFraude tipoExistente = new TipoFraude(UUID.randomUUID(), CategoriaFraude.RECEITA_VENCIDA, "Vencida", 3);
        Fraude fraudeExistente = new Fraude();
        fraudeExistente.setTipoFraude(tipoExistente);

        TipoFraude tipoNovo = new TipoFraude(UUID.randomUUID(), CategoriaFraude.RECEITA_FALSA, "Falsa", 5);

        IaResultadoResponseDto resultado = new IaResultadoResponseDto(
                UUID.randomUUID(),
                receitaId,
                "CE-1",
                "FRAUDE",
                true,
                BigDecimal.valueOf(0.98),
                List.of(
                        new IaResultadoResponseDto.FraudeDto(null, "RECEITA_VENCIDA", "Vencida", 3, "Ja existe"),
                        new IaResultadoResponseDto.FraudeDto(null, "RECEITA_FALSA", "Falsa", 5, "Documento suspeito"),
                        new IaResultadoResponseDto.FraudeDto(null, "CODIGO_DESCONHECIDO", "X", 1, "Ignorar")
                ),
                "Fraude detectada"
        );

        when(receitaRepository.findById(receitaId)).thenReturn(Optional.of(receita));
        when(fraudeRepository.findByReceitaId(receitaId)).thenReturn(List.of(fraudeExistente));
        when(tipoFraudeRepository.findByCodigo(CategoriaFraude.RECEITA_FALSA)).thenReturn(Optional.of(tipoNovo));

        consumer.consumirResultado(resultado);

        verify(fraudeRepository).save(any(Fraude.class));
        verify(receitaRepository).save(receita);
        assertThat(receita.getSituacaoAnalise()).isEqualTo(SituacaoAnalise.FRAUDE_A_CONFIRMAR.getCodigo());
    }

    @Test
    @DisplayName("nao deve sobrescrever situacao quando receita ja confirmada pelo operador")
    void naoDeveSobrescreverSituacaoConfirmada() {
        UUID receitaId = UUID.randomUUID();
        Receita receita = new Receita();
        receita.setId(receitaId);
        receita.setSituacaoAnalise(SituacaoAnalise.FRAUDE_CONFIRMADA.getCodigo());

        when(receitaRepository.findById(receitaId)).thenReturn(Optional.of(receita));
        when(fraudeRepository.findByReceitaId(receitaId)).thenReturn(List.of());

        consumer.consumirResultado(new IaResultadoResponseDto(
                UUID.randomUUID(), receitaId, "CE-1", "FRAUDE", true, BigDecimal.ONE, List.of(), "fraude"));

        assertThat(receita.getSituacaoAnalise()).isEqualTo(SituacaoAnalise.FRAUDE_CONFIRMADA.getCodigo());
        verify(receitaRepository).save(receita);
    }
}
