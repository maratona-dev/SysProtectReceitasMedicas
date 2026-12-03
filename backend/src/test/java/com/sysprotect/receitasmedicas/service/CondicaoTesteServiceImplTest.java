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

import com.sysprotect.receitasmedicas.dto.request.CondicaoTesteRequestDto;
import com.sysprotect.receitasmedicas.dto.response.CondicaoTesteResponseDto;
import com.sysprotect.receitasmedicas.enums.CategoriaFraude;
import com.sysprotect.receitasmedicas.exception.RegistroNaoEncontradoException;
import com.sysprotect.receitasmedicas.exception.RegraDeNegocioException;
import com.sysprotect.receitasmedicas.mapper.CondicaoTesteMapper;
import com.sysprotect.receitasmedicas.model.CondicaoTeste;
import com.sysprotect.receitasmedicas.model.TipoFraude;
import com.sysprotect.receitasmedicas.repository.CondicaoTesteRepository;
import com.sysprotect.receitasmedicas.repository.TipoFraudeRepository;

@ExtendWith(MockitoExtension.class)
class CondicaoTesteServiceImplTest {

    @Mock
    private CondicaoTesteRepository condicaoTesteRepository;

    @Mock
    private TipoFraudeRepository tipoFraudeRepository;

    @Mock
    private CondicaoTesteMapper condicaoTesteMapper;

    @InjectMocks
    private CondicaoTesteServiceImpl condicaoTesteService;

    @Test
    @DisplayName("deve listar condicoes de teste sem filtros")
    void deveListarCondicoesTesteSemFiltros() {
        Pageable pageable = Pageable.unpaged();
        CondicaoTeste condicao = criarCondicao(UUID.randomUUID(), UUID.randomUUID());
        CondicaoTesteResponseDto response = criarResponse(condicao);

        when(condicaoTesteRepository.findAll(pageable)).thenReturn(new PageImpl<>(List.of(condicao)));
        when(condicaoTesteMapper.toResponse(condicao)).thenReturn(response);

        Page<CondicaoTesteResponseDto> resultado = condicaoTesteService.findAll(pageable);

        assertThat(resultado.getContent()).containsExactly(response);
        verify(condicaoTesteRepository).findAll(pageable);
    }

    @Test
    @DisplayName("deve listar condicoes de teste aplicando filtros")
    void deveListarCondicoesTesteComFiltros() {
        Pageable pageable = Pageable.unpaged();
        Page<CondicaoTeste> page = new PageImpl<>(List.of());
        doReturn(page).when(condicaoTesteRepository).findBy(any(PredicateSpecification.class), any());

        Page<CondicaoTesteResponseDto> resultado = condicaoTesteService.findAll(
                pageable, UUID.randomUUID(), "crm_ativo", true);

        assertThat(resultado).isNotNull();
        verify(condicaoTesteRepository).findBy(any(PredicateSpecification.class), any());
    }

    @Test
    @DisplayName("deve buscar condicao de teste por id com sucesso")
    void deveBuscarCondicaoTestePorIdComSucesso() {
        UUID id = UUID.randomUUID();
        CondicaoTeste condicao = criarCondicao(id, UUID.randomUUID());
        CondicaoTesteResponseDto response = criarResponse(condicao);

        when(condicaoTesteRepository.findComTipoFraudeById(id)).thenReturn(Optional.of(condicao));
        when(condicaoTesteMapper.toResponse(condicao)).thenReturn(response);

        CondicaoTesteResponseDto resultado = condicaoTesteService.findById(id);

        assertThat(resultado).isEqualTo(response);
    }

    @Test
    @DisplayName("deve lancar excecao quando condicao de teste nao encontrada")
    void deveLancarExcecaoQuandoCondicaoTesteNaoEncontrada() {
        UUID id = UUID.randomUUID();
        when(condicaoTesteRepository.findComTipoFraudeById(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> condicaoTesteService.findById(id))
                .isInstanceOf(RegistroNaoEncontradoException.class);
    }

    @Test
    @DisplayName("deve criar condicao de teste normalizando operador")
    void deveCriarCondicaoTesteComSucesso() {
        UUID tipoFraudeId = UUID.randomUUID();
        UUID condicaoId = UUID.randomUUID();
        TipoFraude tipoFraude = new TipoFraude(tipoFraudeId, CategoriaFraude.MEDICO_INVALIDO, "Medico invalido", 5);
        CondicaoTesteRequestDto dto = new CondicaoTesteRequestDto(tipoFraudeId, "crm_ativo", "equals", "false", true);
        CondicaoTeste model = new CondicaoTeste();
        CondicaoTeste saved = criarCondicao(condicaoId, tipoFraudeId);
        CondicaoTesteResponseDto response = criarResponse(saved);

        when(tipoFraudeRepository.findById(tipoFraudeId)).thenReturn(Optional.of(tipoFraude));
        when(condicaoTesteMapper.toModel(dto)).thenReturn(model);
        when(condicaoTesteRepository.save(model)).thenReturn(saved);
        when(condicaoTesteMapper.toResponse(saved)).thenReturn(response);

        CondicaoTesteResponseDto resultado = condicaoTesteService.create(dto);

        assertThat(resultado).isEqualTo(response);
        assertThat(model.getOperador()).isEqualTo("EQUALS");
        assertThat(model.getTipoFraude()).isEqualTo(tipoFraude);
    }

    @Test
    @DisplayName("deve lancar excecao quando tipo de fraude nao existe na criacao")
    void deveLancarExcecaoQuandoTipoFraudeInexistente() {
        UUID tipoFraudeId = UUID.randomUUID();
        CondicaoTesteRequestDto dto = new CondicaoTesteRequestDto(tipoFraudeId, "crm_ativo", "EQUALS", "false", true);
        when(tipoFraudeRepository.findById(tipoFraudeId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> condicaoTesteService.create(dto))
                .isInstanceOf(RegistroNaoEncontradoException.class);
        verify(condicaoTesteRepository, never()).save(any());
    }

    @Test
    @DisplayName("deve lancar excecao quando operador nao permitido")
    void deveLancarExcecaoQuandoOperadorInvalido() {
        UUID tipoFraudeId = UUID.randomUUID();
        TipoFraude tipoFraude = new TipoFraude(tipoFraudeId, CategoriaFraude.MEDICO_INVALIDO, "Medico invalido", 5);
        CondicaoTesteRequestDto dto = new CondicaoTesteRequestDto(tipoFraudeId, "crm_ativo", "INVALID_OP", "false", true);
        when(tipoFraudeRepository.findById(tipoFraudeId)).thenReturn(Optional.of(tipoFraude));

        assertThatThrownBy(() -> condicaoTesteService.create(dto))
                .isInstanceOf(RegraDeNegocioException.class);
        verify(condicaoTesteRepository, never()).save(any());
    }

    @Test
    @DisplayName("deve atualizar condicao de teste com sucesso")
    void deveAtualizarCondicaoTesteComSucesso() {
        UUID id = UUID.randomUUID();
        UUID tipoFraudeId = UUID.randomUUID();
        CondicaoTeste existente = criarCondicao(id, tipoFraudeId);
        TipoFraude tipoFraude = existente.getTipoFraude();
        CondicaoTesteRequestDto dto = new CondicaoTesteRequestDto(tipoFraudeId, "validade_ok", "EQUALS", "false", true);
        CondicaoTesteResponseDto response = criarResponse(existente);

        when(condicaoTesteRepository.findComTipoFraudeById(id)).thenReturn(Optional.of(existente));
        when(tipoFraudeRepository.findById(tipoFraudeId)).thenReturn(Optional.of(tipoFraude));
        when(condicaoTesteRepository.save(existente)).thenReturn(existente);
        when(condicaoTesteMapper.toResponse(existente)).thenReturn(response);

        CondicaoTesteResponseDto resultado = condicaoTesteService.update(id, dto);

        assertThat(resultado).isEqualTo(response);
        verify(condicaoTesteMapper).updateModel(dto, existente);
        verify(condicaoTesteRepository).save(existente);
    }

    @Test
    @DisplayName("deve excluir condicao de teste com sucesso")
    void deveExcluirCondicaoTesteComSucesso() {
        UUID id = UUID.randomUUID();
        CondicaoTeste condicao = criarCondicao(id, UUID.randomUUID());
        when(condicaoTesteRepository.findById(id)).thenReturn(Optional.of(condicao));

        condicaoTesteService.delete(id);

        verify(condicaoTesteRepository).delete(condicao);
    }

    private CondicaoTeste criarCondicao(UUID id, UUID tipoFraudeId) {
        TipoFraude tipoFraude = new TipoFraude(tipoFraudeId, CategoriaFraude.MEDICO_INVALIDO, "Medico invalido", 5);
        return new CondicaoTeste(id, tipoFraude, "crm_ativo", "EQUALS", "false", true);
    }

    private CondicaoTesteResponseDto criarResponse(CondicaoTeste condicao) {
        return new CondicaoTesteResponseDto(
                condicao.getId(),
                condicao.getTipoFraude().getId(),
                condicao.getTipoFraude().getCodigo(),
                condicao.getCampoAlvo(),
                condicao.getOperador(),
                condicao.getValorEsperado(),
                condicao.getAtiva()
        );
    }
}
