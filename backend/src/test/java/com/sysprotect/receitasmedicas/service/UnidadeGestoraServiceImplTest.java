package com.sysprotect.receitasmedicas.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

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

import com.sysprotect.receitasmedicas.dto.request.UnidadeGestoraRequestDto;
import com.sysprotect.receitasmedicas.dto.response.UnidadeGestoraResponseDto;
import com.sysprotect.receitasmedicas.exception.RegistroNaoEncontradoException;
import com.sysprotect.receitasmedicas.exception.RegraDeNegocioException;
import com.sysprotect.receitasmedicas.mapper.UnidadeGestoraMapper;
import com.sysprotect.receitasmedicas.model.UnidadeGestora;
import com.sysprotect.receitasmedicas.repository.ReceitaRepository;
import com.sysprotect.receitasmedicas.repository.TalaoAtivoRepository;
import com.sysprotect.receitasmedicas.repository.TalaoSuspensoRepository;
import com.sysprotect.receitasmedicas.repository.UnidadeGestoraRepository;

@ExtendWith(MockitoExtension.class)
class UnidadeGestoraServiceImplTest {

    @Mock
    private UnidadeGestoraRepository unidadeGestoraRepository;

    @Mock
    private UnidadeGestoraMapper unidadeGestoraMapper;

    @Mock
    private ReceitaRepository receitaRepository;

    @Mock
    private TalaoAtivoRepository talaoAtivoRepository;

    @Mock
    private TalaoSuspensoRepository talaoSuspensoRepository;

    @InjectMocks
    private UnidadeGestoraServiceImpl unidadeGestoraService;

    @Test
    @DisplayName("deve listar todas unidades gestoras paginadas")
    void deveListarUnidadesGestorasSemFiltros() {
        Pageable pageable = Pageable.unpaged();
        UnidadeGestora unidade = criarUnidade(UUID.randomUUID());
        UnidadeGestoraResponseDto response = criarResponse(unidade.getId());

        when(unidadeGestoraRepository.findAll(pageable)).thenReturn(new PageImpl<>(List.of(unidade)));
        when(unidadeGestoraMapper.toResponse(unidade)).thenReturn(response);

        Page<UnidadeGestoraResponseDto> resultado = unidadeGestoraService.findAll(pageable);

        assertThat(resultado.getContent()).containsExactly(response);
        verify(unidadeGestoraRepository).findAll(pageable);
    }

    @Test
    @DisplayName("deve listar unidades gestoras aplicando filtros")
    void deveListarUnidadesGestorasComFiltros() {
        Pageable pageable = Pageable.unpaged();
        Page<UnidadeGestora> page = new PageImpl<>(List.of());
        doReturn(page).when(unidadeGestoraRepository).findBy(any(PredicateSpecification.class), any());

        Page<UnidadeGestoraResponseDto> resultado = unidadeGestoraService.findAll(
                pageable, "UG-001", "Sobral", true);

        assertThat(resultado).isNotNull();
        verify(unidadeGestoraRepository).findBy(any(PredicateSpecification.class), any());
    }

    @Test
    @DisplayName("deve buscar unidade gestora por id com sucesso")
    void deveBuscarUnidadeGestoraPorIdComSucesso() {
        UUID id = UUID.randomUUID();
        UnidadeGestora unidade = criarUnidade(id);
        UnidadeGestoraResponseDto response = criarResponse(id);

        when(unidadeGestoraRepository.findById(id)).thenReturn(Optional.of(unidade));
        when(unidadeGestoraMapper.toResponse(unidade)).thenReturn(response);

        UnidadeGestoraResponseDto resultado = unidadeGestoraService.findById(id);

        assertThat(resultado).isEqualTo(response);
    }

    @Test
    @DisplayName("deve lancar excecao ao buscar unidade gestora inexistente")
    void deveLancarExcecaoQuandoUnidadeGestoraNaoEncontrada() {
        UUID id = UUID.randomUUID();
        when(unidadeGestoraRepository.findById(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> unidadeGestoraService.findById(id))
                .isInstanceOf(RegistroNaoEncontradoException.class);
    }

    @Test
    @DisplayName("deve criar unidade gestora com sucesso")
    void deveCriarUnidadeGestoraComSucesso() {
        UUID id = UUID.randomUUID();
        UnidadeGestoraRequestDto dto = new UnidadeGestoraRequestDto("UG-001", "Sobral", "Desc", true);
        UnidadeGestora model = criarUnidade(null);
        UnidadeGestora saved = criarUnidade(id);
        UnidadeGestoraResponseDto response = criarResponse(id);

        when(unidadeGestoraRepository.existsByCodigo("UG-001")).thenReturn(false);
        when(unidadeGestoraRepository.existsByNome("Sobral")).thenReturn(false);
        when(unidadeGestoraMapper.toModel(dto)).thenReturn(model);
        when(unidadeGestoraRepository.save(model)).thenReturn(saved);
        when(unidadeGestoraMapper.toResponse(saved)).thenReturn(response);

        UnidadeGestoraResponseDto resultado = unidadeGestoraService.create(dto);

        assertThat(resultado).isEqualTo(response);
        verify(unidadeGestoraRepository).save(model);
    }

    @Test
    @DisplayName("deve lancar excecao ao criar unidade gestora com codigo duplicado")
    void deveLancarExcecaoQuandoCodigoDuplicadoNaCriacao() {
        UnidadeGestoraRequestDto dto = new UnidadeGestoraRequestDto("UG-001", "Sobral", "Desc", true);
        when(unidadeGestoraRepository.existsByCodigo("UG-001")).thenReturn(true);

        assertThatThrownBy(() -> unidadeGestoraService.create(dto))
                .isInstanceOf(RegraDeNegocioException.class);
        verify(unidadeGestoraRepository, never()).save(any());
    }

    @Test
    @DisplayName("deve lancar excecao ao criar unidade gestora com nome duplicado")
    void deveLancarExcecaoQuandoNomeDuplicadoNaCriacao() {
        UnidadeGestoraRequestDto dto = new UnidadeGestoraRequestDto("UG-001", "Sobral", "Desc", true);
        when(unidadeGestoraRepository.existsByCodigo("UG-001")).thenReturn(false);
        when(unidadeGestoraRepository.existsByNome("Sobral")).thenReturn(true);

        assertThatThrownBy(() -> unidadeGestoraService.create(dto))
                .isInstanceOf(RegraDeNegocioException.class);
        verify(unidadeGestoraRepository, never()).save(any());
    }

    @Test
    @DisplayName("deve atualizar unidade gestora com sucesso")
    void deveAtualizarUnidadeGestoraComSucesso() {
        UUID id = UUID.randomUUID();
        UnidadeGestoraRequestDto dto = new UnidadeGestoraRequestDto("UG-001", "Sobral Atualizada", "Desc", true);
        UnidadeGestora existente = criarUnidade(id);
        UnidadeGestoraResponseDto response = new UnidadeGestoraResponseDto(id, "UG-001", "Sobral Atualizada", "Desc", true);

        when(unidadeGestoraRepository.findById(id)).thenReturn(Optional.of(existente));
        when(unidadeGestoraRepository.existsByCodigoAndIdNot("UG-001", id)).thenReturn(false);
        when(unidadeGestoraRepository.existsByNomeAndIdNot("Sobral Atualizada", id)).thenReturn(false);
        when(unidadeGestoraRepository.save(existente)).thenReturn(existente);
        when(unidadeGestoraMapper.toResponse(existente)).thenReturn(response);

        UnidadeGestoraResponseDto resultado = unidadeGestoraService.update(id, dto);

        assertThat(resultado).isEqualTo(response);
        verify(unidadeGestoraMapper).updateModel(dto, existente);
        verify(unidadeGestoraRepository).save(existente);
    }

    @Test
    @DisplayName("deve lancar excecao ao atualizar unidade gestora com codigo duplicado")
    void deveLancarExcecaoQuandoCodigoDuplicadoNaAtualizacao() {
        UUID id = UUID.randomUUID();
        UnidadeGestoraRequestDto dto = new UnidadeGestoraRequestDto("UG-002", "Sobral", "Desc", true);
        when(unidadeGestoraRepository.findById(id)).thenReturn(Optional.of(criarUnidade(id)));
        when(unidadeGestoraRepository.existsByCodigoAndIdNot("UG-002", id)).thenReturn(true);

        assertThatThrownBy(() -> unidadeGestoraService.update(id, dto))
                .isInstanceOf(RegraDeNegocioException.class);
    }

    @Test
    @DisplayName("deve lancar excecao ao atualizar unidade gestora com nome duplicado")
    void deveLancarExcecaoQuandoNomeDuplicadoNaAtualizacao() {
        UUID id = UUID.randomUUID();
        UnidadeGestoraRequestDto dto = new UnidadeGestoraRequestDto("UG-001", "Sao Paulo", "Desc", true);
        when(unidadeGestoraRepository.findById(id)).thenReturn(Optional.of(criarUnidade(id)));
        when(unidadeGestoraRepository.existsByCodigoAndIdNot("UG-001", id)).thenReturn(false);
        when(unidadeGestoraRepository.existsByNomeAndIdNot("Sao Paulo", id)).thenReturn(true);

        assertThatThrownBy(() -> unidadeGestoraService.update(id, dto))
                .isInstanceOf(RegraDeNegocioException.class);
    }

    @Test
    @DisplayName("deve excluir unidade gestora sem vinculos com sucesso")
    void deveExcluirUnidadeGestoraComSucesso() {
        UUID id = UUID.randomUUID();
        UnidadeGestora unidade = criarUnidade(id);
        when(unidadeGestoraRepository.findById(id)).thenReturn(Optional.of(unidade));
        when(receitaRepository.existsByUnidadeGestoraId(id)).thenReturn(false);
        when(talaoAtivoRepository.existsByUnidadeGestoraId(id)).thenReturn(false);
        when(talaoSuspensoRepository.existsByUnidadeGestoraId(id)).thenReturn(false);

        unidadeGestoraService.delete(id);

        verify(unidadeGestoraRepository).delete(unidade);
    }

    @Test
    @DisplayName("deve impedir exclusao de unidade gestora vinculada a registros")
    void deveImpedirExclusaoQuandoUnidadeGestoraEstiverEmUso() {
        UUID id = UUID.randomUUID();
        when(unidadeGestoraRepository.findById(id)).thenReturn(Optional.of(criarUnidade(id)));
        when(receitaRepository.existsByUnidadeGestoraId(id)).thenReturn(true);

        assertThatThrownBy(() -> unidadeGestoraService.delete(id))
                .isInstanceOf(RegraDeNegocioException.class);
        verify(unidadeGestoraRepository, never()).delete(any(UnidadeGestora.class));
    }

    private UnidadeGestora criarUnidade(UUID id) {
        UnidadeGestora unidade = new UnidadeGestora();
        unidade.setId(id);
        unidade.setCodigo("UG-001");
        unidade.setNome("Sobral");
        unidade.setDescricao("Desc");
        unidade.setAtivo(true);
        return unidade;
    }

    private UnidadeGestoraResponseDto criarResponse(UUID id) {
        return new UnidadeGestoraResponseDto(id, "UG-001", "Sobral", "Desc", true);
    }
}
