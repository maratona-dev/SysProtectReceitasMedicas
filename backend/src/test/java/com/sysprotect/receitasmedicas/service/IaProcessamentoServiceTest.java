package com.sysprotect.receitasmedicas.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import com.sysprotect.receitasmedicas.config.RabbitMQConfig;
import com.sysprotect.receitasmedicas.dto.request.IaProcessamentoRequestDto;
import com.sysprotect.receitasmedicas.dto.response.IaProcessamentoStatusResponseDto;
import com.sysprotect.receitasmedicas.dto.response.IaResultadoResponseDto;
import com.sysprotect.receitasmedicas.enums.SituacaoAnalise;
import com.sysprotect.receitasmedicas.enums.StatusIaProcessamento;
import com.sysprotect.receitasmedicas.model.IaProcessamento;
import com.sysprotect.receitasmedicas.model.Medico;
import com.sysprotect.receitasmedicas.model.Paciente;
import com.sysprotect.receitasmedicas.model.Receita;
import com.sysprotect.receitasmedicas.model.ReceitaProcessamento;
import com.sysprotect.receitasmedicas.model.UnidadeGestora;
import com.sysprotect.receitasmedicas.repository.AppUserRepository;
import com.sysprotect.receitasmedicas.repository.IaProcessamentoRepository;
import com.sysprotect.receitasmedicas.repository.ReceitaProcessamentoRepository;
import com.sysprotect.receitasmedicas.repository.ReceitaRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.amqp.core.MessagePostProcessor;
import org.springframework.amqp.rabbit.core.RabbitTemplate;

@ExtendWith(MockitoExtension.class)
@DisplayName("Testes do IaProcessamentoService")
class IaProcessamentoServiceTest {

    @Mock
    private RabbitTemplate rabbitTemplate;
    @Mock
    private IaProcessamentoRepository iaProcessamentoRepository;
    @Mock
    private ReceitaRepository receitaRepository;
    @Mock
    private AppUserRepository appUserRepository;
    @Mock
    private ReceitaProcessamentoRepository receitaProcessamentoRepository;
    @Spy
    private ObjectMapper objectMapper = new ObjectMapper();
    @Spy
    private IaProcessamentoRequestFactory requestFactory = new IaProcessamentoRequestFactory();

    @InjectMocks
    private IaProcessamentoService service;

    @Test
    @DisplayName("Publica solicitação com SGUID persistido")
    void deveEnviarSolicitacaoComSguidInformado() {
        UUID sguid = UUID.randomUUID();
        IaProcessamentoRequestDto request = novaSolicitacao(sguid);
        prepararReceita(request.receitaId());
        ArgumentCaptor<IaProcessamentoRequestDto> mensagemCaptor =
                ArgumentCaptor.forClass(IaProcessamentoRequestDto.class);

        UUID resultado = service.enviarParaProcessamento(request);

        assertThat(resultado).isEqualTo(sguid);
        verify(iaProcessamentoRepository).save(any(IaProcessamento.class));
        verify(rabbitTemplate).convertAndSend(
                eq(RabbitMQConfig.EXCHANGE_IA),
                eq(RabbitMQConfig.ROUTING_KEY_PROCESSAMENTO),
                mensagemCaptor.capture(),
                any(MessagePostProcessor.class));
        assertThat(mensagemCaptor.getValue().sguid()).isEqualTo(sguid);
        assertThat(mensagemCaptor.getValue().receitaId()).isEqualTo(request.receitaId());
        assertThat(mensagemCaptor.getValue().pacienteNome()).isEqualTo("Paciente Persistido");
        assertThat(mensagemCaptor.getValue().pacienteCpf()).isNotEqualTo(request.pacienteCpf());
    }

    @Test
    @DisplayName("Gera SGUID quando não informado")
    void deveGerarSguidQuandoNaoInformado() {
        IaProcessamentoRequestDto request = novaSolicitacao(null);
        prepararReceita(request.receitaId());
        ArgumentCaptor<IaProcessamentoRequestDto> mensagemCaptor =
                ArgumentCaptor.forClass(IaProcessamentoRequestDto.class);

        UUID resultado = service.enviarParaProcessamento(request);

        assertThat(resultado).isNotNull();
        verify(rabbitTemplate).convertAndSend(
                eq(RabbitMQConfig.EXCHANGE_IA),
                eq(RabbitMQConfig.ROUTING_KEY_PROCESSAMENTO),
                mensagemCaptor.capture(),
                any(MessagePostProcessor.class));
        assertThat(mensagemCaptor.getValue().sguid()).isEqualTo(resultado);
    }

    @Test
    @DisplayName("Marca receita com fraude indicada para revisão humana")
    void devePersistirResultadoEAtualizarSituacaoDaReceita() {
        UUID sguid = UUID.randomUUID();
        UUID receitaId = UUID.randomUUID();
        Receita receita = novaReceita(receitaId);
        IaProcessamento processamento = new IaProcessamento(sguid, receita);
        ReceitaProcessamento imagem = new ReceitaProcessamento();
        when(iaProcessamentoRepository.findById(sguid)).thenReturn(Optional.of(processamento));
        when(iaProcessamentoRepository.findFirstByReceita_IdOrderByCriadoEmDesc(receitaId))
                .thenReturn(Optional.of(processamento));
        when(receitaProcessamentoRepository.findByReceitaId(receitaId)).thenReturn(Optional.of(imagem));
        IaResultadoResponseDto resultado = new IaResultadoResponseDto(
                sguid,
                receitaId,
                receita.getCodigoReceita(),
                "FRAUDE_A_CONFIRMAR",
                true,
                new BigDecimal("0.97"),
                List.of(new IaResultadoResponseDto.FraudeDto(
                        null, "ASSINATURA", "Assinatura inconsistente", 4, "Evidência descrita")),
                "Revisão humana necessária");

        service.processarResultado(resultado);

        assertThat(receita.getSituacaoAnalise()).isEqualTo(SituacaoAnalise.FRAUDE_A_CONFIRMAR.getCodigo());
        assertThat(processamento.getStatus()).isEqualTo(StatusIaProcessamento.CONCLUIDO);
        assertThat(processamento.getResultadoJson()).contains("\"fraude\":true");
        assertThat(processamento.getResultadoJson()).contains("\"status\":\"FRAUDE_A_CONFIRMAR\"");
        assertThat(imagem.getStatus()).isEqualTo(
                com.sysprotect.receitasmedicas.enums.StatusProcessamentoReceita.CONCLUIDO);
        assertThat(imagem.getResultadoGemini()).contains("\"fraude\":true");
        verify(receitaRepository).save(receita);
        verify(iaProcessamentoRepository).save(processamento);
    }

    @Test
    @DisplayName("Classifica suspeitas com confiança abaixo do limiar como SUSPEITA")
    void classificaSuspeitaComConfiancaBaixa() {
        UUID sguid = UUID.randomUUID();
        Receita receita = novaReceita(UUID.randomUUID());
        IaProcessamento processamento = new IaProcessamento(sguid, receita);
        when(iaProcessamentoRepository.findById(sguid)).thenReturn(Optional.of(processamento));
        when(iaProcessamentoRepository.findFirstByReceita_IdOrderByCriadoEmDesc(receita.getId()))
                .thenReturn(Optional.of(processamento));
        IaResultadoResponseDto resultado = new IaResultadoResponseDto(
                sguid,
                receita.getId(),
                receita.getCodigoReceita(),
                "FRAUDE_A_CONFIRMAR",
                true,
                new BigDecimal("0.79"),
                List.of(new IaResultadoResponseDto.FraudeDto(
                        null, "DIVERGENCIA", "Divergência", 2, "Evidência para revisão")),
                "Revisão humana necessária");

        service.processarResultado(resultado);

        assertThat(receita.getSituacaoAnalise()).isEqualTo(SituacaoAnalise.SUSPEITA.getCodigo());
        assertThat(processamento.getResultadoJson()).contains("\"status\":\"SUSPEITA\"");
        verify(receitaRepository).save(receita);
    }

    @Test
    @DisplayName("Classifica confiança exatamente no limiar como fraude a confirmar")
    void classificaConfiancaNoLimiarComoFraudeAConfirmar() {
        UUID sguid = UUID.randomUUID();
        Receita receita = novaReceita(UUID.randomUUID());
        IaProcessamento processamento = new IaProcessamento(sguid, receita);
        when(iaProcessamentoRepository.findById(sguid)).thenReturn(Optional.of(processamento));
        when(iaProcessamentoRepository.findFirstByReceita_IdOrderByCriadoEmDesc(receita.getId()))
                .thenReturn(Optional.of(processamento));
        IaResultadoResponseDto resultado = new IaResultadoResponseDto(
                sguid,
                receita.getId(),
                receita.getCodigoReceita(),
                "SUSPEITA",
                true,
                new BigDecimal("0.80"),
                List.of(new IaResultadoResponseDto.FraudeDto(
                        null, "DIVERGENCIA", "Divergência", 4, "Evidência objetiva")),
                "Revisão humana necessária");

        service.processarResultado(resultado);

        assertThat(receita.getSituacaoAnalise()).isEqualTo(
                SituacaoAnalise.FRAUDE_A_CONFIRMAR.getCodigo());
        assertThat(processamento.getResultadoJson())
                .contains("\"status\":\"FRAUDE_A_CONFIRMAR\"");
    }

    @Test
    @DisplayName("Não aplica resposta atrasada de processamento antigo à receita")
    void ignoraRespostaAtrasadaDeProcessamentoAntigo() {
        UUID sguidAntigo = UUID.randomUUID();
        Receita receita = novaReceita(UUID.randomUUID());
        IaProcessamento processamentoAntigo = new IaProcessamento(sguidAntigo, receita);
        IaProcessamento processamentoAtual = new IaProcessamento(UUID.randomUUID(), receita);
        when(iaProcessamentoRepository.findById(sguidAntigo))
                .thenReturn(Optional.of(processamentoAntigo));
        when(iaProcessamentoRepository.findFirstByReceita_IdOrderByCriadoEmDesc(receita.getId()))
                .thenReturn(Optional.of(processamentoAtual));
        IaResultadoResponseDto resultado = new IaResultadoResponseDto(
                sguidAntigo,
                receita.getId(),
                receita.getCodigoReceita(),
                "FRAUDE_A_CONFIRMAR",
                true,
                new BigDecimal("0.95"),
                List.of(new IaResultadoResponseDto.FraudeDto(
                        null, "DIVERGENCIA", "Divergência", 5, "Evidência objetiva")),
                "Revisão humana necessária");

        service.processarResultado(resultado);

        assertThat(receita.getSituacaoAnalise()).isEqualTo(SituacaoAnalise.NORMAL.getCodigo());
        assertThat(processamentoAntigo.getStatus()).isEqualTo(StatusIaProcessamento.CONCLUIDO);
        verifyNoInteractions(receitaRepository);
    }

    @Test
    @DisplayName("Consulta a execução mais recente de uma receita")
    void consultaStatusMaisRecentePorReceita() {
        UUID receitaId = UUID.randomUUID();
        IaProcessamento processamento = new IaProcessamento(UUID.randomUUID(), novaReceita(receitaId));
        when(iaProcessamentoRepository.findFirstByReceita_IdOrderByCriadoEmDesc(receitaId))
                .thenReturn(Optional.of(processamento));

        IaProcessamentoStatusResponseDto status = service.consultarPorReceita(receitaId);

        assertThat(status.sguid()).isEqualTo(processamento.getSguid());
        assertThat(status.receitaId()).isEqualTo(receitaId);
        assertThat(status.status()).isEqualTo(StatusIaProcessamento.PENDENTE);
    }

    @Test
    @DisplayName("Não sobrescreve uma decisão já tomada pelo operador")
    void naoSobrescreveSituacaoJaDecidida() {
        UUID sguid = UUID.randomUUID();
        Receita receita = novaReceita(UUID.randomUUID());
        receita.setSituacaoAnalise(SituacaoAnalise.FALSO_POSITIVO.getCodigo());
        IaProcessamento processamento = new IaProcessamento(sguid, receita);
        when(iaProcessamentoRepository.findById(sguid)).thenReturn(Optional.of(processamento));
        IaResultadoResponseDto resultado = new IaResultadoResponseDto(
                sguid, receita.getId(), receita.getCodigoReceita(), "FRAUDE_A_CONFIRMAR",
                true, new BigDecimal("0.9"),
                List.of(new IaResultadoResponseDto.FraudeDto(
                        null, "ASSINATURA", "Evidência", 2, "Sinalização para operador")),
                "Revisão necessária");

        service.processarResultado(resultado);

        assertThat(receita.getSituacaoAnalise()).isEqualTo(SituacaoAnalise.FALSO_POSITIVO.getCodigo());
        verifyNoInteractions(receitaRepository);
    }

    @Test
    @DisplayName("Ignora resposta associada a uma receita diferente")
    void rejeitaRespostaDeOutraReceita() {
        UUID sguid = UUID.randomUUID();
        Receita receita = novaReceita(UUID.randomUUID());
        IaProcessamento processamento = new IaProcessamento(sguid, receita);
        when(iaProcessamentoRepository.findById(sguid)).thenReturn(Optional.of(processamento));
        IaResultadoResponseDto resultado = new IaResultadoResponseDto(
                sguid, UUID.randomUUID(), receita.getCodigoReceita(), "NORMAL",
                false, BigDecimal.ZERO, List.of(), "Sem inconsistências");

        assertThatThrownBy(() -> service.processarResultado(resultado))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("não corresponde");
        verifyNoInteractions(receitaRepository);
    }

    @Test
    @DisplayName("Rejeita suspeita sem evidências")
    void rejeitaRespostaFraudulentaSemEvidencias() {
        UUID sguid = UUID.randomUUID();
        UUID receitaId = UUID.randomUUID();
        Receita receita = novaReceita(receitaId);
        when(iaProcessamentoRepository.findById(sguid))
                .thenReturn(Optional.of(new IaProcessamento(sguid, receita)));
        IaResultadoResponseDto resultado = new IaResultadoResponseDto(
                sguid, receitaId, receita.getCodigoReceita(), "FRAUDE",
                true, new BigDecimal("0.9"), List.of(), "Revisão necessária");

        assertThatThrownBy(() -> service.processarResultado(resultado))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("inconsistente");
        verify(iaProcessamentoRepository, org.mockito.Mockito.never()).save(any(IaProcessamento.class));
        verifyNoInteractions(receitaRepository);
    }

    @Test
    @DisplayName("Não reprocessa solicitação já concluída")
    void naoReprocessaSolicitacaoConcluida() {
        UUID sguid = UUID.randomUUID();
        IaProcessamento processamento = new IaProcessamento(sguid, novaReceita(UUID.randomUUID()));
        processamento.setStatus(StatusIaProcessamento.CONCLUIDO);
        when(iaProcessamentoRepository.findById(sguid)).thenReturn(Optional.of(processamento));

        assertThat(service.marcarComoProcessando(sguid)).isFalse();
        assertThat(processamento.getTentativas()).isZero();
    }

    @Test
    @DisplayName("Retorna status somente para usuário autorizado na unidade")
    void consultaStatusParaUsuarioDaUnidadeGestora() {
        UUID sguid = UUID.randomUUID();
        UUID unidadeId = UUID.randomUUID();
        Receita receita = novaReceita(UUID.randomUUID());
        UnidadeGestora unidade = new UnidadeGestora();
        unidade.setId(unidadeId);
        receita.setUnidadeGestora(unidade);
        IaProcessamento processamento = new IaProcessamento(sguid, receita);
        when(iaProcessamentoRepository.findById(sguid)).thenReturn(Optional.of(processamento));
        when(appUserRepository.existsByUsernameAndUnidadesGestoras_IdAndUnidadesGestoras_AtivoTrue(
                "usuario", unidadeId)).thenReturn(true);

        IaProcessamentoStatusResponseDto status = service.consultar(sguid, "usuario");

        assertThat(status.sguid()).isEqualTo(sguid);
        assertThat(status.status()).isEqualTo(StatusIaProcessamento.PENDENTE);
        verify(appUserRepository).existsByUsernameAndUnidadesGestoras_IdAndUnidadesGestoras_AtivoTrue(
                "usuario", unidadeId);
    }

    @Test
    @DisplayName("Bloqueia consulta fora da unidade autorizada")
    void bloqueiaConsultaDeOutraUnidadeGestora() {
        UUID sguid = UUID.randomUUID();
        UUID unidadeId = UUID.randomUUID();
        Receita receita = novaReceita(UUID.randomUUID());
        UnidadeGestora unidade = new UnidadeGestora();
        unidade.setId(unidadeId);
        receita.setUnidadeGestora(unidade);
        when(iaProcessamentoRepository.findById(sguid))
                .thenReturn(Optional.of(new IaProcessamento(sguid, receita)));
        when(appUserRepository.existsByUsernameAndUnidadesGestoras_IdAndUnidadesGestoras_AtivoTrue(
                "usuario", unidadeId)).thenReturn(false);

        assertThatThrownBy(() -> service.consultar(sguid, "usuario"))
                .isInstanceOf(org.springframework.security.access.AccessDeniedException.class);
    }

    @Test
    @DisplayName("Bloqueia publicação manual fora da unidade autorizada")
    void bloqueiaPublicacaoForaDaUnidadeGestora() {
        IaProcessamentoRequestDto request = novaSolicitacao(UUID.randomUUID());
        Receita receita = novaReceita(request.receitaId());
        when(iaProcessamentoRepository.existsById(request.sguid())).thenReturn(false);
        when(receitaRepository.findForIaProcessamentoById(request.receitaId()))
                .thenReturn(Optional.of(receita));
        when(appUserRepository.existsByUsernameAndUnidadesGestoras_IdAndUnidadesGestoras_AtivoTrue(
                eq("usuario"), any())).thenReturn(false);

        assertThatThrownBy(() -> service.enviarParaProcessamento(request, "usuario"))
                .isInstanceOf(org.springframework.security.access.AccessDeniedException.class);
        verifyNoInteractions(rabbitTemplate);
    }

    private void prepararReceita(UUID receitaId) {
        when(iaProcessamentoRepository.existsById(any())).thenReturn(false);
        when(receitaRepository.findForIaProcessamentoById(receitaId))
                .thenReturn(Optional.of(novaReceita(receitaId)));
    }

    private Receita novaReceita(UUID id) {
        Receita receita = new Receita();
        receita.setId(id);
        receita.setCodigoReceita("REC-2026-001");
        receita.setHashConteudo("hash-001");
        receita.setDataEmissao(LocalDateTime.of(2026, 1, 1, 10, 0));
        receita.setDataValidade(LocalDate.of(2026, 2, 1));
        receita.setSituacaoAnalise(SituacaoAnalise.NORMAL.getCodigo());
        Paciente paciente = new Paciente();
        paciente.setId(UUID.randomUUID());
        paciente.setNome("Paciente Persistido");
        paciente.setCpf("11111111111");
        receita.setPaciente(paciente);
        Medico medico = new Medico();
        medico.setId(UUID.randomUUID());
        medico.setNome("Médico Persistido");
        receita.setMedico(medico);
        UnidadeGestora unidade = new UnidadeGestora();
        unidade.setId(UUID.randomUUID());
        receita.setUnidadeGestora(unidade);
        return receita;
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
                List.of());
    }
}
