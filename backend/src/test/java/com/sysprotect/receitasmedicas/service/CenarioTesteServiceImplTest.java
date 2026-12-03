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

import com.sysprotect.receitasmedicas.dto.request.CenarioTesteRequestDto;
import com.sysprotect.receitasmedicas.dto.response.CenarioTesteResponseDto;
import com.sysprotect.receitasmedicas.exception.RegistroNaoEncontradoException;
import com.sysprotect.receitasmedicas.mapper.CenarioTesteMapper;
import com.sysprotect.receitasmedicas.model.CenarioTeste;
import com.sysprotect.receitasmedicas.model.CondicaoTeste;
import com.sysprotect.receitasmedicas.repository.CenarioTesteRepository;
import com.sysprotect.receitasmedicas.repository.CondicaoTesteRepository;

@ExtendWith(MockitoExtension.class)
class CenarioTesteServiceImplTest {

    @Mock
    private CenarioTesteRepository cenarioTesteRepository;

    @Mock
    private CondicaoTesteRepository condicaoTesteRepository;

    @Mock
    private CenarioTesteMapper cenarioTesteMapper;

    @InjectMocks
    private CenarioTesteServiceImpl cenarioTesteService;

    @Test
    @DisplayName("deve listar cenarios de teste sem filtros")
    void deveListarCenariosTesteSemFiltros() {
        Pageable pageable = Pageable.unpaged();
        CenarioTeste cenario = criarCenario(UUID.randomUUID(), UUID.randomUUID());
        CenarioTesteResponseDto response = criarResponse(cenario);

        when(cenarioTesteRepository.findAll(pageable)).thenReturn(new PageImpl<>(List.of(cenario)));
        when(cenarioTesteMapper.toResponse(cenario)).thenReturn(response);

        Page<CenarioTesteResponseDto> resultado = cenarioTesteService.findAll(pageable);

        assertThat(resultado.getContent()).containsExactly(response);
        verify(cenarioTesteRepository).findAll(pageable);
    }

    @Test
    @DisplayName("deve listar cenarios de teste aplicando filtros")
    void deveListarCenariosTesteComFiltros() {
        Pageable pageable = Pageable.unpaged();
        Page<CenarioTeste> page = new PageImpl<>(List.of());
        doReturn(page).when(cenarioTesteRepository).findBy(any(PredicateSpecification.class), any());

        Page<CenarioTesteResponseDto> resultado = cenarioTesteService.findAll(
                pageable, UUID.randomUUID(), "CRM inativo", true);

        assertThat(resultado).isNotNull();
        verify(cenarioTesteRepository).findBy(any(PredicateSpecification.class), any());
    }

    @Test
    @DisplayName("deve buscar cenario de teste por id com sucesso")
    void deveBuscarCenarioTestePorIdComSucesso() {
        UUID id = UUID.randomUUID();
        CenarioTeste cenario = criarCenario(id, UUID.randomUUID());
        CenarioTesteResponseDto response = criarResponse(cenario);

        when(cenarioTesteRepository.findComCondicaoById(id)).thenReturn(Optional.of(cenario));
        when(cenarioTesteMapper.toResponse(cenario)).thenReturn(response);

        CenarioTesteResponseDto resultado = cenarioTesteService.findById(id);

        assertThat(resultado).isEqualTo(response);
    }

    @Test
    @DisplayName("deve lancar excecao quando cenario de teste nao encontrado")
    void deveLancarExcecaoQuandoCenarioTesteNaoEncontrado() {
        UUID id = UUID.randomUUID();
        when(cenarioTesteRepository.findComCondicaoById(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> cenarioTesteService.findById(id))
                .isInstanceOf(RegistroNaoEncontradoException.class);
    }

    @Test
    @DisplayName("deve criar cenario de teste com sucesso")
    void deveCriarCenarioTesteComSucesso() {
        UUID condicaoId = UUID.randomUUID();
        UUID cenarioId = UUID.randomUUID();
        CondicaoTeste condicao = new CondicaoTeste();
        condicao.setId(condicaoId);
        CenarioTesteRequestDto dto = new CenarioTesteRequestDto(condicaoId, "CRM inativo", "crm_ativo = false", true);
        CenarioTeste model = new CenarioTeste();
        CenarioTeste saved = criarCenario(cenarioId, condicaoId);
        CenarioTesteResponseDto response = criarResponse(saved);

        when(condicaoTesteRepository.findById(condicaoId)).thenReturn(Optional.of(condicao));
        when(cenarioTesteMapper.toModel(dto)).thenReturn(model);
        when(cenarioTesteRepository.save(model)).thenReturn(saved);
        when(cenarioTesteMapper.toResponse(saved)).thenReturn(response);

        CenarioTesteResponseDto resultado = cenarioTesteService.create(dto);

        assertThat(resultado).isEqualTo(response);
        assertThat(model.getCondicaoTeste()).isEqualTo(condicao);
    }

    @Test
    @DisplayName("deve lancar excecao quando condicao de teste nao existe na criacao")
    void deveLancarExcecaoQuandoCondicaoTesteInexistente() {
        UUID condicaoId = UUID.randomUUID();
        CenarioTesteRequestDto dto = new CenarioTesteRequestDto(condicaoId, "CRM inativo", "crm_ativo = false", true);
        when(condicaoTesteRepository.findById(condicaoId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> cenarioTesteService.create(dto))
                .isInstanceOf(RegistroNaoEncontradoException.class);
        verify(cenarioTesteRepository, never()).save(any());
    }

    @Test
    @DisplayName("deve atualizar cenario de teste com sucesso")
    void deveAtualizarCenarioTesteComSucesso() {
        UUID id = UUID.randomUUID();
        UUID condicaoId = UUID.randomUUID();
        CenarioTeste existente = criarCenario(id, condicaoId);
        CondicaoTeste condicao = existente.getCondicaoTeste();
        CenarioTesteRequestDto dto = new CenarioTesteRequestDto(condicaoId, "CRM ativo", "crm_ativo = true", false);
        CenarioTesteResponseDto response = criarResponse(existente);

        when(cenarioTesteRepository.findComCondicaoById(id)).thenReturn(Optional.of(existente));
        when(condicaoTesteRepository.findById(condicaoId)).thenReturn(Optional.of(condicao));
        when(cenarioTesteRepository.save(existente)).thenReturn(existente);
        when(cenarioTesteMapper.toResponse(existente)).thenReturn(response);

        CenarioTesteResponseDto resultado = cenarioTesteService.update(id, dto);

        assertThat(resultado).isEqualTo(response);
        verify(cenarioTesteMapper).updateModel(dto, existente);
        verify(cenarioTesteRepository).save(existente);
    }

    @Test
    @DisplayName("deve excluir cenario de teste com sucesso")
    void deveExcluirCenarioTesteComSucesso() {
        UUID id = UUID.randomUUID();
        CenarioTeste cenario = criarCenario(id, UUID.randomUUID());
        when(cenarioTesteRepository.findById(id)).thenReturn(Optional.of(cenario));

        cenarioTesteService.delete(id);

        verify(cenarioTesteRepository).delete(cenario);
    }

    private CenarioTeste criarCenario(UUID id, UUID condicaoId) {
        CondicaoTeste condicao = new CondicaoTeste();
        condicao.setId(condicaoId);
        return new CenarioTeste(id, condicao, "CRM inativo", "crm_ativo = false", true);
    }

    private CenarioTesteResponseDto criarResponse(CenarioTeste cenario) {
        return new CenarioTesteResponseDto(
                cenario.getId(),
                cenario.getCondicaoTeste().getId(),
                cenario.getNome(),
                cenario.getEntradaSimulada(),
                cenario.getFraudeEsperada()
        );
    }
}
