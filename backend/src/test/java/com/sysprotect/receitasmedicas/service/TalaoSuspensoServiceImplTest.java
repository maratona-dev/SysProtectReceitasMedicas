package com.sysprotect.receitasmedicas.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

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

import com.sysprotect.receitasmedicas.dto.request.TalaoSuspensoRequestDto;
import com.sysprotect.receitasmedicas.dto.response.TalaoSuspensoResponseDto;
import com.sysprotect.receitasmedicas.dto.response.UnidadeGestoraResponseDto;
import com.sysprotect.receitasmedicas.dto.response.UsuarioResumoResponseDto;
import com.sysprotect.receitasmedicas.exception.RegistroNaoEncontradoException;
import com.sysprotect.receitasmedicas.exception.RegraDeNegocioException;
import com.sysprotect.receitasmedicas.mapper.TalaoSuspensoMapper;
import com.sysprotect.receitasmedicas.model.AppUser;
import com.sysprotect.receitasmedicas.model.TalaoSuspenso;
import com.sysprotect.receitasmedicas.model.UnidadeGestora;
import com.sysprotect.receitasmedicas.repository.TalaoSuspensoRepository;
import com.sysprotect.receitasmedicas.repository.UnidadeGestoraRepository;

@ExtendWith(MockitoExtension.class)
class TalaoSuspensoServiceImplTest {

    @Mock
    private TalaoSuspensoRepository talaoSuspensoRepository;

    @Mock
    private UnidadeGestoraRepository unidadeGestoraRepository;

    @Mock
    private UsuarioAutenticadoService usuarioAutenticadoService;

    @Mock
    private TalaoSuspensoMapper talaoSuspensoMapper;

    @InjectMocks
    private TalaoSuspensoServiceImpl talaoSuspensoService;

    @Test
    @DisplayName("deve listar taloes suspensos sem filtros")
    void deveListarTaloesSuspensosSemFiltros() {
        Pageable pageable = Pageable.unpaged();
        TalaoSuspenso talao = criarTalao(UUID.randomUUID(), UUID.randomUUID());
        TalaoSuspensoResponseDto response = criarResponse(talao);

        when(talaoSuspensoRepository.findAll(pageable)).thenReturn(new PageImpl<>(List.of(talao)));
        when(talaoSuspensoMapper.toResponse(talao)).thenReturn(response);

        Page<TalaoSuspensoResponseDto> resultado = talaoSuspensoService.findAll(pageable);

        assertThat(resultado.getContent()).containsExactly(response);
    }

    @Test
    @DisplayName("deve listar taloes suspensos aplicando filtros")
    void deveListarTaloesSuspensosComFiltros() {
        Pageable pageable = Pageable.unpaged();
        Page<TalaoSuspenso> page = new PageImpl<>(List.of());
        doReturn(page).when(talaoSuspensoRepository).findBy(any(PredicateSpecification.class), any());

        Page<TalaoSuspensoResponseDto> resultado = talaoSuspensoService.findAll(pageable, UUID.randomUUID(), "a");

        assertThat(resultado).isNotNull();
        verify(talaoSuspensoRepository).findBy(any(PredicateSpecification.class), any());
    }

    @Test
    @DisplayName("deve buscar talao suspenso por id com sucesso")
    void deveBuscarTalaoSuspensoPorId() {
        UUID id = UUID.randomUUID();
        TalaoSuspenso talao = criarTalao(id, UUID.randomUUID());
        TalaoSuspensoResponseDto response = criarResponse(talao);

        when(talaoSuspensoRepository.findComDetalhesById(id)).thenReturn(Optional.of(talao));
        when(talaoSuspensoMapper.toResponse(talao)).thenReturn(response);

        TalaoSuspensoResponseDto resultado = talaoSuspensoService.findById(id);

        assertThat(resultado).isEqualTo(response);
    }

    @Test
    @DisplayName("deve lancar excecao quando talao suspenso nao encontrado")
    void deveLancarExcecaoQuandoTalaoSuspensoNaoEncontrado() {
        UUID id = UUID.randomUUID();
        when(talaoSuspensoRepository.findComDetalhesById(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> talaoSuspensoService.findById(id))
                .isInstanceOf(RegistroNaoEncontradoException.class);
    }

    @Test
    @DisplayName("deve cadastrar talao suspenso com sucesso")
    void deveCriarTalaoSuspensoComSucesso() {
        UUID unidadeId = UUID.randomUUID();
        UUID talaoId = UUID.randomUUID();
        TalaoSuspensoRequestDto dto = new TalaoSuspensoRequestDto(unidadeId, "a", 1, 100, "Suspenso");
        UnidadeGestora unidade = criarUnidade(unidadeId, true);
        AppUser usuario = criarUsuario();
        TalaoSuspenso model = new TalaoSuspenso();
        TalaoSuspenso saved = criarTalao(talaoId, unidadeId);
        TalaoSuspensoResponseDto response = criarResponse(saved);

        when(unidadeGestoraRepository.findById(unidadeId)).thenReturn(Optional.of(unidade));
        when(talaoSuspensoRepository.existsFaixaSobreposta(unidadeId, "A", 1, 100)).thenReturn(false);
        when(usuarioAutenticadoService.obterUsuarioAutenticado()).thenReturn(usuario);
        when(talaoSuspensoMapper.toModel(dto)).thenReturn(model);
        when(talaoSuspensoRepository.save(model)).thenReturn(saved);
        when(talaoSuspensoMapper.toResponse(saved)).thenReturn(response);

        TalaoSuspensoResponseDto resultado = talaoSuspensoService.create(dto);

        assertThat(resultado).isEqualTo(response);
        assertThat(model.getSerie()).isEqualTo("A");
        assertThat(model.getUsuarioCadastro()).isEqualTo(usuario);
        verify(usuarioAutenticadoService).validarVinculoUnidadeGestora(unidadeId);
    }

    @Test
    @DisplayName("deve impedir criacao de talao suspenso quando numeracao inicial maior que final")
    void deveLancarExcecaoQuandoFaixaInvalida() {
        TalaoSuspensoRequestDto dto = new TalaoSuspensoRequestDto(UUID.randomUUID(), "A", 200, 100, null);

        assertThatThrownBy(() -> talaoSuspensoService.create(dto))
                .isInstanceOf(RegraDeNegocioException.class);
        verify(talaoSuspensoRepository, never()).save(any());
    }

    @Test
    @DisplayName("deve impedir criacao de talao suspenso com faixa sobreposta")
    void deveLancarExcecaoQuandoFaixaSobreposta() {
        UUID unidadeId = UUID.randomUUID();
        TalaoSuspensoRequestDto dto = new TalaoSuspensoRequestDto(unidadeId, "A", 1, 100, null);
        when(unidadeGestoraRepository.findById(unidadeId)).thenReturn(Optional.of(criarUnidade(unidadeId, true)));
        when(talaoSuspensoRepository.existsFaixaSobreposta(unidadeId, "A", 1, 100)).thenReturn(true);

        assertThatThrownBy(() -> talaoSuspensoService.create(dto))
                .isInstanceOf(RegraDeNegocioException.class);
    }

    @Test
    @DisplayName("deve atualizar talao suspenso com sucesso")
    void deveAtualizarTalaoSuspensoComSucesso() {
        UUID id = UUID.randomUUID();
        UUID unidadeId = UUID.randomUUID();
        TalaoSuspensoRequestDto dto = new TalaoSuspensoRequestDto(unidadeId, "A", 1, 200, "Atualizado");
        TalaoSuspenso existente = criarTalao(id, unidadeId);
        AppUser usuario = criarUsuario();
        TalaoSuspensoResponseDto response = criarResponse(existente);

        when(talaoSuspensoRepository.findComDetalhesById(id)).thenReturn(Optional.of(existente));
        when(unidadeGestoraRepository.findById(unidadeId)).thenReturn(Optional.of(existente.getUnidadeGestora()));
        when(talaoSuspensoRepository.existsFaixaSobrepostaExcluindoId(unidadeId, "A", 1, 200, id)).thenReturn(false);
        when(usuarioAutenticadoService.obterUsuarioAutenticado()).thenReturn(usuario);
        when(talaoSuspensoRepository.save(existente)).thenReturn(existente);
        when(talaoSuspensoMapper.toResponse(existente)).thenReturn(response);

        TalaoSuspensoResponseDto resultado = talaoSuspensoService.update(id, dto);

        assertThat(resultado).isEqualTo(response);
        assertThat(existente.getUsuarioAlteracao()).isEqualTo(usuario);
        verify(talaoSuspensoMapper).updateModel(dto, existente);
    }

    @Test
    @DisplayName("deve excluir talao suspenso validando vinculo com unidade gestora")
    void deveExcluirTalaoSuspensoComSucesso() {
        UUID id = UUID.randomUUID();
        UUID unidadeId = UUID.randomUUID();
        TalaoSuspenso talao = criarTalao(id, unidadeId);
        when(talaoSuspensoRepository.findComDetalhesById(id)).thenReturn(Optional.of(talao));

        talaoSuspensoService.delete(id);

        verify(usuarioAutenticadoService).validarVinculoUnidadeGestora(unidadeId);
        verify(talaoSuspensoRepository).delete(talao);
    }

    private UnidadeGestora criarUnidade(UUID id, boolean ativo) {
        UnidadeGestora ug = new UnidadeGestora();
        ug.setId(id);
        ug.setCodigo("UG-001");
        ug.setNome("Sobral");
        ug.setAtivo(ativo);
        return ug;
    }

    private AppUser criarUsuario() {
        AppUser user = new AppUser("admin", "hash", "Admin");
        user.setId(UUID.randomUUID());
        return user;
    }

    private TalaoSuspenso criarTalao(UUID id, UUID unidadeId) {
        TalaoSuspenso talao = new TalaoSuspenso();
        talao.setId(id);
        talao.setUnidadeGestora(criarUnidade(unidadeId, true));
        talao.setSerie("A");
        talao.setNumeracaoInicial(1);
        talao.setNumeracaoFinal(100);
        talao.setUsuarioCadastro(criarUsuario());
        talao.setDataCriacao(LocalDateTime.now());
        return talao;
    }

    private TalaoSuspensoResponseDto criarResponse(TalaoSuspenso talao) {
        return new TalaoSuspensoResponseDto(
                talao.getId(),
                new UnidadeGestoraResponseDto(talao.getUnidadeGestora().getId(), "UG-001", "Sobral", null, true),
                talao.getSerie(),
                talao.getNumeracaoInicial(),
                talao.getNumeracaoFinal(),
                talao.getObservacao(),
                new UsuarioResumoResponseDto(talao.getUsuarioCadastro().getId(), "admin", "Admin"),
                null,
                talao.getDataCriacao(),
                talao.getDataAlteracao()
        );
    }
}
