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

import com.sysprotect.receitasmedicas.dto.request.TalaoAtivoRequestDto;
import com.sysprotect.receitasmedicas.dto.response.TalaoAtivoResponseDto;
import com.sysprotect.receitasmedicas.dto.response.UnidadeGestoraResponseDto;
import com.sysprotect.receitasmedicas.dto.response.UsuarioResumoResponseDto;
import com.sysprotect.receitasmedicas.exception.RegistroNaoEncontradoException;
import com.sysprotect.receitasmedicas.exception.RegraDeNegocioException;
import com.sysprotect.receitasmedicas.mapper.TalaoAtivoMapper;
import com.sysprotect.receitasmedicas.model.AppUser;
import com.sysprotect.receitasmedicas.model.TalaoAtivo;
import com.sysprotect.receitasmedicas.model.UnidadeGestora;
import com.sysprotect.receitasmedicas.repository.TalaoAtivoRepository;
import com.sysprotect.receitasmedicas.repository.UnidadeGestoraRepository;

@ExtendWith(MockitoExtension.class)
class TalaoAtivoServiceImplTest {

    @Mock
    private TalaoAtivoRepository talaoAtivoRepository;

    @Mock
    private UnidadeGestoraRepository unidadeGestoraRepository;

    @Mock
    private UsuarioAutenticadoService usuarioAutenticadoService;

    @Mock
    private TalaoAtivoMapper talaoAtivoMapper;

    @InjectMocks
    private TalaoAtivoServiceImpl talaoAtivoService;

    @Test
    @DisplayName("deve listar taloes ativos sem filtros")
    void deveListarTaloesAtivosSemFiltros() {
        Pageable pageable = Pageable.unpaged();
        TalaoAtivo talao = criarTalao(UUID.randomUUID(), UUID.randomUUID());
        TalaoAtivoResponseDto response = criarResponse(talao);

        when(talaoAtivoRepository.findAll(pageable)).thenReturn(new PageImpl<>(List.of(talao)));
        when(talaoAtivoMapper.toResponse(talao)).thenReturn(response);

        Page<TalaoAtivoResponseDto> resultado = talaoAtivoService.findAll(pageable);

        assertThat(resultado.getContent()).containsExactly(response);
    }

    @Test
    @DisplayName("deve listar taloes ativos aplicando filtros")
    void deveListarTaloesAtivosComFiltros() {
        Pageable pageable = Pageable.unpaged();
        Page<TalaoAtivo> page = new PageImpl<>(List.of());
        doReturn(page).when(talaoAtivoRepository).findBy(any(PredicateSpecification.class), any());

        Page<TalaoAtivoResponseDto> resultado = talaoAtivoService.findAll(pageable, UUID.randomUUID(), "a");

        assertThat(resultado).isNotNull();
        verify(talaoAtivoRepository).findBy(any(PredicateSpecification.class), any());
    }

    @Test
    @DisplayName("deve buscar talao ativo por id com sucesso")
    void deveBuscarTalaoAtivoPorId() {
        UUID id = UUID.randomUUID();
        TalaoAtivo talao = criarTalao(id, UUID.randomUUID());
        TalaoAtivoResponseDto response = criarResponse(talao);

        when(talaoAtivoRepository.findComDetalhesById(id)).thenReturn(Optional.of(talao));
        when(talaoAtivoMapper.toResponse(talao)).thenReturn(response);

        TalaoAtivoResponseDto resultado = talaoAtivoService.findById(id);

        assertThat(resultado).isEqualTo(response);
    }

    @Test
    @DisplayName("deve lancar excecao quando talao ativo nao encontrado")
    void deveLancarExcecaoQuandoTalaoAtivoNaoEncontrado() {
        UUID id = UUID.randomUUID();
        when(talaoAtivoRepository.findComDetalhesById(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> talaoAtivoService.findById(id))
                .isInstanceOf(RegistroNaoEncontradoException.class);
    }

    @Test
    @DisplayName("deve cadastrar talao ativo com sucesso")
    void deveCriarTalaoAtivoComSucesso() {
        UUID unidadeId = UUID.randomUUID();
        UUID talaoId = UUID.randomUUID();
        TalaoAtivoRequestDto dto = new TalaoAtivoRequestDto(unidadeId, "a", 1, 100, "Obs");
        UnidadeGestora unidade = criarUnidade(unidadeId, true);
        AppUser usuario = criarUsuario();
        TalaoAtivo model = new TalaoAtivo();
        TalaoAtivo saved = criarTalao(talaoId, unidadeId);
        TalaoAtivoResponseDto response = criarResponse(saved);

        when(unidadeGestoraRepository.findById(unidadeId)).thenReturn(Optional.of(unidade));
        when(talaoAtivoRepository.existsFaixaSobreposta(unidadeId, "A", 1, 100)).thenReturn(false);
        when(usuarioAutenticadoService.obterUsuarioAutenticado()).thenReturn(usuario);
        when(talaoAtivoMapper.toModel(dto)).thenReturn(model);
        when(talaoAtivoRepository.save(model)).thenReturn(saved);
        when(talaoAtivoMapper.toResponse(saved)).thenReturn(response);

        TalaoAtivoResponseDto resultado = talaoAtivoService.create(dto);

        assertThat(resultado).isEqualTo(response);
        assertThat(model.getSerie()).isEqualTo("A");
        assertThat(model.getUsuarioCadastro()).isEqualTo(usuario);
        verify(usuarioAutenticadoService).validarVinculoUnidadeGestora(unidadeId);
    }

    @Test
    @DisplayName("deve impedir criacao de talao ativo quando numeracao inicial maior que final")
    void deveLancarExcecaoQuandoFaixaInvalida() {
        TalaoAtivoRequestDto dto = new TalaoAtivoRequestDto(UUID.randomUUID(), "A", 200, 100, null);

        assertThatThrownBy(() -> talaoAtivoService.create(dto))
                .isInstanceOf(RegraDeNegocioException.class);
        verify(talaoAtivoRepository, never()).save(any());
    }

    @Test
    @DisplayName("deve impedir criacao de talao ativo quando unidade gestora inativa")
    void deveLancarExcecaoQuandoUnidadeGestoraInativa() {
        UUID unidadeId = UUID.randomUUID();
        TalaoAtivoRequestDto dto = new TalaoAtivoRequestDto(unidadeId, "A", 1, 100, null);
        when(unidadeGestoraRepository.findById(unidadeId)).thenReturn(Optional.of(criarUnidade(unidadeId, false)));

        assertThatThrownBy(() -> talaoAtivoService.create(dto))
                .isInstanceOf(RegraDeNegocioException.class);
    }

    @Test
    @DisplayName("deve impedir criacao de talao ativo com faixa sobreposta")
    void deveLancarExcecaoQuandoFaixaSobreposta() {
        UUID unidadeId = UUID.randomUUID();
        TalaoAtivoRequestDto dto = new TalaoAtivoRequestDto(unidadeId, "A", 1, 100, null);
        when(unidadeGestoraRepository.findById(unidadeId)).thenReturn(Optional.of(criarUnidade(unidadeId, true)));
        when(talaoAtivoRepository.existsFaixaSobreposta(unidadeId, "A", 1, 100)).thenReturn(true);

        assertThatThrownBy(() -> talaoAtivoService.create(dto))
                .isInstanceOf(RegraDeNegocioException.class);
    }

    @Test
    @DisplayName("deve atualizar talao ativo com sucesso")
    void deveAtualizarTalaoAtivoComSucesso() {
        UUID id = UUID.randomUUID();
        UUID unidadeId = UUID.randomUUID();
        TalaoAtivoRequestDto dto = new TalaoAtivoRequestDto(unidadeId, "A", 1, 200, "Atualizado");
        TalaoAtivo existente = criarTalao(id, unidadeId);
        AppUser usuario = criarUsuario();
        TalaoAtivoResponseDto response = criarResponse(existente);

        when(talaoAtivoRepository.findComDetalhesById(id)).thenReturn(Optional.of(existente));
        when(unidadeGestoraRepository.findById(unidadeId)).thenReturn(Optional.of(existente.getUnidadeGestora()));
        when(talaoAtivoRepository.existsFaixaSobrepostaExcluindoId(unidadeId, "A", 1, 200, id)).thenReturn(false);
        when(usuarioAutenticadoService.obterUsuarioAutenticado()).thenReturn(usuario);
        when(talaoAtivoRepository.save(existente)).thenReturn(existente);
        when(talaoAtivoMapper.toResponse(existente)).thenReturn(response);

        TalaoAtivoResponseDto resultado = talaoAtivoService.update(id, dto);

        assertThat(resultado).isEqualTo(response);
        assertThat(existente.getUsuarioAlteracao()).isEqualTo(usuario);
        verify(talaoAtivoMapper).updateModel(dto, existente);
    }

    @Test
    @DisplayName("deve excluir talao ativo validando vinculo com unidade gestora")
    void deveExcluirTalaoAtivoComSucesso() {
        UUID id = UUID.randomUUID();
        UUID unidadeId = UUID.randomUUID();
        TalaoAtivo talao = criarTalao(id, unidadeId);
        when(talaoAtivoRepository.findComDetalhesById(id)).thenReturn(Optional.of(talao));

        talaoAtivoService.delete(id);

        verify(usuarioAutenticadoService).validarVinculoUnidadeGestora(unidadeId);
        verify(talaoAtivoRepository).delete(talao);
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

    private TalaoAtivo criarTalao(UUID id, UUID unidadeId) {
        TalaoAtivo talao = new TalaoAtivo();
        talao.setId(id);
        talao.setUnidadeGestora(criarUnidade(unidadeId, true));
        talao.setSerie("A");
        talao.setNumeracaoInicial(1);
        talao.setNumeracaoFinal(100);
        talao.setUsuarioCadastro(criarUsuario());
        talao.setDataCriacao(LocalDateTime.now());
        return talao;
    }

    private TalaoAtivoResponseDto criarResponse(TalaoAtivo talao) {
        return new TalaoAtivoResponseDto(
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
