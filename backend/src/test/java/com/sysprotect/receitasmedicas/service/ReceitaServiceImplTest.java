package com.sysprotect.receitasmedicas.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.PredicateSpecification;

import com.sysprotect.receitasmedicas.dto.request.IaProcessamentoRequestDto;
import com.sysprotect.receitasmedicas.dto.request.ReceitaItemRequestDto;
import com.sysprotect.receitasmedicas.dto.request.ReceitaRequestDto;
import com.sysprotect.receitasmedicas.dto.response.ReceitaResponseDto;
import com.sysprotect.receitasmedicas.enums.CategoriaFraude;
import com.sysprotect.receitasmedicas.enums.SituacaoAnalise;
import com.sysprotect.receitasmedicas.exception.RegistroNaoEncontradoException;
import com.sysprotect.receitasmedicas.exception.RegraDeNegocioException;
import com.sysprotect.receitasmedicas.mapper.ReceitaItemMapper;
import com.sysprotect.receitasmedicas.mapper.ReceitaMapper;
import com.sysprotect.receitasmedicas.model.Fraude;
import com.sysprotect.receitasmedicas.model.Medicamento;
import com.sysprotect.receitasmedicas.model.Medico;
import com.sysprotect.receitasmedicas.model.Paciente;
import com.sysprotect.receitasmedicas.model.Receita;
import com.sysprotect.receitasmedicas.model.ReceitaItem;
import com.sysprotect.receitasmedicas.model.TipoFraude;
import com.sysprotect.receitasmedicas.model.UnidadeGestora;
import com.sysprotect.receitasmedicas.repository.FraudeRepository;
import com.sysprotect.receitasmedicas.repository.MedicamentoRepository;
import com.sysprotect.receitasmedicas.repository.MedicoRepository;
import com.sysprotect.receitasmedicas.repository.PacienteRepository;
import com.sysprotect.receitasmedicas.repository.ReceitaItemRepository;
import com.sysprotect.receitasmedicas.repository.ReceitaRepository;
import com.sysprotect.receitasmedicas.repository.TalaoSuspensoRepository;
import com.sysprotect.receitasmedicas.repository.TipoFraudeRepository;
import com.sysprotect.receitasmedicas.repository.UnidadeGestoraRepository;

@ExtendWith(MockitoExtension.class)
class ReceitaServiceImplTest {

    @Mock
    private ReceitaRepository receitaRepository;
    @Mock
    private ReceitaItemRepository receitaItemRepository;
    @Mock
    private FraudeRepository fraudeRepository;
    @Mock
    private PacienteRepository pacienteRepository;
    @Mock
    private MedicoRepository medicoRepository;
    @Mock
    private MedicamentoRepository medicamentoRepository;
    @Mock
    private UnidadeGestoraRepository unidadeGestoraRepository;
    @Mock
    private TipoFraudeRepository tipoFraudeRepository;
    @Mock
    private TalaoSuspensoRepository talaoSuspensoRepository;
    @Mock
    private UsuarioAutenticadoService usuarioAutenticadoService;
    @Mock
    private IaProcessamentoService iaProcessamentoService;
    @Mock
    private ReceitaMapper receitaMapper;
    @Mock
    private ReceitaItemMapper receitaItemMapper;

    @InjectMocks
    private ReceitaServiceImpl receitaService;

    @Test
    @DisplayName("deve listar receitas sem filtros")
    void deveListarReceitasSemFiltros() {
        Pageable pageable = Pageable.unpaged();
        Receita receita = new Receita();
        ReceitaResponseDto response = criarResponse(UUID.randomUUID(), SituacaoAnalise.NORMAL);

        when(receitaRepository.findAll(pageable)).thenReturn(new PageImpl<>(List.of(receita)));
        when(receitaMapper.toResponse(receita)).thenReturn(response);

        Page<ReceitaResponseDto> resultado = receitaService.findAll(pageable);

        assertThat(resultado.getContent()).containsExactly(response);
    }

    @Test
    @DisplayName("deve listar receitas aplicando filtros")
    void deveListarReceitasComFiltros() {
        Pageable pageable = Pageable.unpaged();
        Page<Receita> page = new PageImpl<>(List.of());
        doReturn(page).when(receitaRepository).findBy(any(PredicateSpecification.class), any());

        Page<ReceitaResponseDto> resultado = receitaService.findAll(
                pageable, "CE-123", SituacaoAnalise.SUSPEITA,
                UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID());

        assertThat(resultado).isNotNull();
        verify(receitaRepository).findBy(any(PredicateSpecification.class), any());
    }

    @Test
    @DisplayName("deve buscar receita por id carregando itens e fraudes")
    void deveBuscarReceitaPorIdComSucesso() {
        UUID id = UUID.randomUUID();
        Receita receita = new Receita();
        receita.setId(id);
        ReceitaResponseDto response = criarResponse(id, SituacaoAnalise.NORMAL);

        when(receitaRepository.findComRelacionamentosById(id)).thenReturn(Optional.of(receita));
        when(receitaItemRepository.findByReceitaId(id)).thenReturn(List.of());
        when(fraudeRepository.findByReceitaId(id)).thenReturn(List.of());
        when(receitaMapper.toResponse(receita)).thenReturn(response);

        ReceitaResponseDto resultado = receitaService.findById(id);

        assertThat(resultado).isEqualTo(response);
    }

    @Test
    @DisplayName("deve lancar excecao quando receita nao encontrada")
    void deveLancarExcecaoQuandoReceitaNaoEncontrada() {
        UUID id = UUID.randomUUID();
        when(receitaRepository.findComRelacionamentosById(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> receitaService.findById(id))
                .isInstanceOf(RegistroNaoEncontradoException.class);
    }

    @Test
    @DisplayName("deve cadastrar receita valida com situacao NORMAL e enviar para fila IA")
    void deveCriarReceitaNormalComSucesso() {
        UUID pacienteId = UUID.randomUUID();
        UUID medicoId = UUID.randomUUID();
        UUID unidadeId = UUID.randomUUID();
        UUID medicamentoId = UUID.randomUUID();
        UUID receitaId = UUID.randomUUID();

        ReceitaRequestDto dto = criarRequest(
                "CE-31850010-A", "hash-ok", LocalDateTime.now(), LocalDate.now().plusDays(15),
                "ASSINATURA-OK", pacienteId, medicoId, unidadeId, medicamentoId, BigDecimal.TEN);

        Paciente paciente = new Paciente(pacienteId, "Joao", "12345678901", LocalDate.of(1990, 1, 1), true);
        Medico medico = new Medico(medicoId, "Dr. Savio", "5649", "CE", "Psiquiatria", true);
        UnidadeGestora unidade = criarUnidade(unidadeId, true);
        Medicamento medicamento = new Medicamento(medicamentoId, "Ritalina", "123", "Metilfenidato",
                BigDecimal.valueOf(60), "mg", true, true);

        Receita receitaModel = new Receita();
        receitaModel.setDataEmissao(dto.dataEmissao());
        receitaModel.setDataValidade(dto.dataValidade());
        receitaModel.setAssinaturaDigital(dto.assinaturaDigital());
        ReceitaItem itemModel = new ReceitaItem(null, null, null, BigDecimal.TEN, 1, "1x ao dia");
        ReceitaResponseDto response = criarResponse(receitaId, SituacaoAnalise.NORMAL);

        when(receitaRepository.existsByCodigoReceita("CE-31850010-A")).thenReturn(false);
        when(receitaRepository.existsByHashConteudo("hash-ok")).thenReturn(false);
        when(unidadeGestoraRepository.findById(unidadeId)).thenReturn(Optional.of(unidade));
        when(pacienteRepository.findById(pacienteId)).thenReturn(Optional.of(paciente));
        when(medicoRepository.findById(medicoId)).thenReturn(Optional.of(medico));
        when(medicamentoRepository.findById(medicamentoId)).thenReturn(Optional.of(medicamento));
        when(receitaMapper.toModel(dto)).thenReturn(receitaModel);
        when(receitaItemMapper.toModel(any(ReceitaItemRequestDto.class))).thenReturn(itemModel);
        when(talaoSuspensoRepository.existsNumeroEmFaixaSuspensa(unidadeId, "A", 31850010)).thenReturn(false);
        when(receitaRepository.save(receitaModel)).thenReturn(receitaModel);
        when(receitaMapper.toResponse(receitaModel)).thenReturn(response);

        ReceitaResponseDto resultado = receitaService.create(dto);

        assertThat(resultado).isEqualTo(response);
        assertThat(receitaModel.getSituacaoAnalise()).isEqualTo(SituacaoAnalise.NORMAL.getCodigo());
        assertThat(receitaModel.getAssinaturaValida()).isTrue();
        assertThat(receitaModel.getValidadeOk()).isTrue();
        assertThat(receitaModel.getFraudes()).isEmpty();
        verify(usuarioAutenticadoService).validarVinculoUnidadeGestora(unidadeId);
        verify(iaProcessamentoService).enviarParaProcessamento(any(IaProcessamentoRequestDto.class));
    }

    @Test
    @DisplayName("deve registrar fraudes sincronas e marcar receita como SUSPEITA")
    void deveRegistrarFraudesSincronasQuandoRegrasVioladas() {
        UUID pacienteId = UUID.randomUUID();
        UUID medicoId = UUID.randomUUID();
        UUID unidadeId = UUID.randomUUID();
        UUID medicamentoId = UUID.randomUUID();
        UUID receitaId = UUID.randomUUID();

        ReceitaRequestDto dto = criarRequest(
                "CE-31851050-A", "hash-suspeito", LocalDateTime.now().minusDays(40),
                LocalDate.now().minusDays(1), "   ",
                pacienteId, medicoId, unidadeId, medicamentoId, BigDecimal.valueOf(100));

        Paciente paciente = new Paciente(pacienteId, "Joao", "12345678901", LocalDate.of(1990, 1, 1), false);
        Medico medico = new Medico(medicoId, "Dr. Savio", "5649", "CE", "Psiquiatria", false);
        UnidadeGestora unidade = criarUnidade(unidadeId, true);
        Medicamento medicamento = new Medicamento(medicamentoId, "Ritalina", "123", "Metilfenidato",
                BigDecimal.valueOf(60), "mg", true, false);

        Receita receitaModel = new Receita();
        receitaModel.setDataEmissao(dto.dataEmissao());
        receitaModel.setDataValidade(dto.dataValidade());
        receitaModel.setAssinaturaDigital(dto.assinaturaDigital());
        ReceitaItem itemModel = new ReceitaItem(null, null, null, BigDecimal.valueOf(100), 1, "1x ao dia");
        ReceitaResponseDto response = criarResponse(receitaId, SituacaoAnalise.SUSPEITA);

        when(receitaRepository.existsByCodigoReceita("CE-31851050-A")).thenReturn(false);
        when(receitaRepository.existsByHashConteudo("hash-suspeito")).thenReturn(false);
        when(unidadeGestoraRepository.findById(unidadeId)).thenReturn(Optional.of(unidade));
        when(pacienteRepository.findById(pacienteId)).thenReturn(Optional.of(paciente));
        when(medicoRepository.findById(medicoId)).thenReturn(Optional.of(medico));
        when(medicamentoRepository.findById(medicamentoId)).thenReturn(Optional.of(medicamento));
        when(receitaMapper.toModel(dto)).thenReturn(receitaModel);
        when(receitaItemMapper.toModel(any(ReceitaItemRequestDto.class))).thenReturn(itemModel);
        when(talaoSuspensoRepository.existsNumeroEmFaixaSuspensa(unidadeId, "A", 31851050)).thenReturn(true);
        when(tipoFraudeRepository.findByCodigo(any(CategoriaFraude.class))).thenAnswer(inv -> {
            CategoriaFraude cat = inv.getArgument(0);
            return Optional.of(new TipoFraude(UUID.randomUUID(), cat, cat.getNome(), 5));
        });
        when(receitaRepository.save(receitaModel)).thenReturn(receitaModel);
        when(receitaMapper.toResponse(receitaModel)).thenReturn(response);

        ReceitaResponseDto resultado = receitaService.create(dto);

        assertThat(resultado).isEqualTo(response);
        assertThat(receitaModel.getSituacaoAnalise()).isEqualTo(SituacaoAnalise.SUSPEITA.getCodigo());
        assertThat(receitaModel.getAssinaturaValida()).isFalse();
        assertThat(receitaModel.getValidadeOk()).isFalse();
        assertThat(receitaModel.getFraudes()).hasSize(7);
    }

    @Test
    @DisplayName("deve impedir cadastro de receita com codigo duplicado")
    void deveLancarExcecaoQuandoCodigoReceitaDuplicado() {
        ReceitaRequestDto dto = criarRequest(
                "CE-001", "hash", LocalDateTime.now(), LocalDate.now().plusDays(10),
                "ASS", UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID(), BigDecimal.TEN);
        when(receitaRepository.existsByCodigoReceita("CE-001")).thenReturn(true);

        assertThatThrownBy(() -> receitaService.create(dto))
                .isInstanceOf(RegraDeNegocioException.class);
        verify(receitaRepository, never()).save(any());
    }

    @Test
    @DisplayName("deve impedir cadastro de receita com hash duplicado")
    void deveLancarExcecaoQuandoHashConteudoDuplicado() {
        ReceitaRequestDto dto = criarRequest(
                "CE-001", "hash-dup", LocalDateTime.now(), LocalDate.now().plusDays(10),
                "ASS", UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID(), BigDecimal.TEN);
        when(receitaRepository.existsByCodigoReceita("CE-001")).thenReturn(false);
        when(receitaRepository.existsByHashConteudo("hash-dup")).thenReturn(true);

        assertThatThrownBy(() -> receitaService.create(dto))
                .isInstanceOf(RegraDeNegocioException.class);
    }

    @Test
    @DisplayName("deve impedir cadastro quando data de validade anterior a data de emissao")
    void deveLancarExcecaoQuandoDataValidadeAnteriorEmissao() {
        LocalDateTime emissao = LocalDateTime.of(2026, 5, 10, 10, 0);
        LocalDate validade = LocalDate.of(2026, 5, 9);
        ReceitaRequestDto dto = criarRequest(
                "CE-001", "hash", emissao, validade,
                "ASS", UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID(), BigDecimal.TEN);

        assertThatThrownBy(() -> receitaService.create(dto))
                .isInstanceOf(RegraDeNegocioException.class);
    }

    @Test
    @DisplayName("deve atualizar situacao para FALSO_POSITIVO e resolver fraudes vinculadas")
    void deveAtualizarSituacaoParaFalsoPositivoEResolverFraudes() {
        UUID id = UUID.randomUUID();
        Receita receita = new Receita();
        receita.setId(id);
        Fraude fraude = new Fraude();
        fraude.setResolvida(false);
        ReceitaResponseDto response = criarResponse(id, SituacaoAnalise.FALSO_POSITIVO);

        when(receitaRepository.findComRelacionamentosById(id)).thenReturn(Optional.of(receita));
        when(fraudeRepository.findByReceitaId(id)).thenReturn(List.of(fraude));
        when(receitaRepository.save(receita)).thenReturn(receita);
        when(receitaItemRepository.findByReceitaId(id)).thenReturn(List.of());
        when(receitaMapper.toResponse(receita)).thenReturn(response);

        ReceitaResponseDto resultado = receitaService.atualizarSituacao(id, SituacaoAnalise.FALSO_POSITIVO);

        assertThat(resultado).isEqualTo(response);
        assertThat(receita.getSituacaoAnalise()).isEqualTo(SituacaoAnalise.FALSO_POSITIVO.getCodigo());
        assertThat(fraude.getResolvida()).isTrue();
    }

    @Test
    @DisplayName("deve lancar excecao ao atualizar situacao nula")
    void deveLancarExcecaoQuandoSituacaoNula() {
        assertThatThrownBy(() -> receitaService.atualizarSituacao(UUID.randomUUID(), null))
                .isInstanceOf(RegraDeNegocioException.class);
    }

    @Test
    @DisplayName("deve excluir receita validando vinculo com unidade gestora")
    void deveExcluirReceitaComSucesso() {
        UUID id = UUID.randomUUID();
        UUID unidadeId = UUID.randomUUID();
        Receita receita = new Receita();
        receita.setId(id);
        receita.setUnidadeGestora(criarUnidade(unidadeId, true));

        when(receitaRepository.findComRelacionamentosById(id)).thenReturn(Optional.of(receita));

        receitaService.delete(id);

        verify(usuarioAutenticadoService).validarVinculoUnidadeGestora(unidadeId);
        verify(receitaRepository).delete(receita);
    }

    private UnidadeGestora criarUnidade(UUID id, boolean ativo) {
        UnidadeGestora ug = new UnidadeGestora();
        ug.setId(id);
        ug.setCodigo("UG-001");
        ug.setNome("Sobral");
        ug.setAtivo(ativo);
        return ug;
    }

    private ReceitaRequestDto criarRequest(
            String codigo,
            String hash,
            LocalDateTime emissao,
            LocalDate validade,
            String assinatura,
            UUID pacienteId,
            UUID medicoId,
            UUID unidadeId,
            UUID medicamentoId,
            BigDecimal dosagem) {
        return new ReceitaRequestDto(
                codigo,
                hash,
                emissao,
                validade,
                assinatura,
                pacienteId,
                medicoId,
                unidadeId,
                List.of(new ReceitaItemRequestDto(medicamentoId, dosagem, 1, "1x ao dia"))
        );
    }

    private ReceitaResponseDto criarResponse(UUID id, SituacaoAnalise situacao) {
        return new ReceitaResponseDto(
                id,
                "CE-31850010-A",
                "hash",
                LocalDateTime.now(),
                LocalDate.now().plusDays(15),
                true,
                true,
                situacao,
                situacao.getNome(),
                null,
                null,
                null,
                List.of(),
                List.of()
        );
    }
}
