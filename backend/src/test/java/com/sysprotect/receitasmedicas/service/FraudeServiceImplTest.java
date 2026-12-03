package com.sysprotect.receitasmedicas.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doReturn;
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

import com.sysprotect.receitasmedicas.dto.response.FraudeResponseDto;
import com.sysprotect.receitasmedicas.enums.CategoriaFraude;
import com.sysprotect.receitasmedicas.exception.RegistroNaoEncontradoException;
import com.sysprotect.receitasmedicas.mapper.FraudeMapper;
import com.sysprotect.receitasmedicas.model.Fraude;
import com.sysprotect.receitasmedicas.model.Receita;
import com.sysprotect.receitasmedicas.model.TipoFraude;
import com.sysprotect.receitasmedicas.repository.FraudeRepository;

@ExtendWith(MockitoExtension.class)
class FraudeServiceImplTest {

    @Mock
    private FraudeRepository fraudeRepository;

    @Mock
    private FraudeMapper fraudeMapper;

    @InjectMocks
    private FraudeServiceImpl fraudeService;

    @Test
    @DisplayName("deve listar fraudes sem filtros")
    void deveListarFraudesSemFiltros() {
        Pageable pageable = Pageable.unpaged();
        Fraude fraude = criarFraude(UUID.randomUUID(), UUID.randomUUID());
        FraudeResponseDto response = criarResponse(fraude);

        when(fraudeRepository.findAll(pageable)).thenReturn(new PageImpl<>(List.of(fraude)));
        when(fraudeMapper.toResponse(fraude)).thenReturn(response);

        Page<FraudeResponseDto> resultado = fraudeService.findAll(pageable);

        assertThat(resultado.getContent()).containsExactly(response);
    }

    @Test
    @DisplayName("deve listar fraudes aplicando filtros")
    void deveListarFraudesComFiltros() {
        Pageable pageable = Pageable.unpaged();
        Page<Fraude> page = new PageImpl<>(List.of());
        doReturn(page).when(fraudeRepository).findBy(any(PredicateSpecification.class), any());

        Page<FraudeResponseDto> resultado = fraudeService.findAll(
                pageable, UUID.randomUUID(), CategoriaFraude.RECEITA_FALSA, false);

        assertThat(resultado).isNotNull();
        verify(fraudeRepository).findBy(any(PredicateSpecification.class), any());
    }

    @Test
    @DisplayName("deve buscar fraude por id com sucesso")
    void deveBuscarFraudePorIdComSucesso() {
        UUID id = UUID.randomUUID();
        Fraude fraude = criarFraude(id, UUID.randomUUID());
        FraudeResponseDto response = criarResponse(fraude);

        when(fraudeRepository.findComDetalhesById(id)).thenReturn(Optional.of(fraude));
        when(fraudeMapper.toResponse(fraude)).thenReturn(response);

        FraudeResponseDto resultado = fraudeService.findById(id);

        assertThat(resultado).isEqualTo(response);
    }

    @Test
    @DisplayName("deve lancar excecao quando fraude nao encontrada")
    void deveLancarExcecaoQuandoFraudeNaoEncontrada() {
        UUID id = UUID.randomUUID();
        when(fraudeRepository.findComDetalhesById(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> fraudeService.findById(id))
                .isInstanceOf(RegistroNaoEncontradoException.class);
    }

    @Test
    @DisplayName("deve listar fraudes de uma receita")
    void deveListarFraudesPorReceita() {
        UUID receitaId = UUID.randomUUID();
        Fraude fraude = criarFraude(UUID.randomUUID(), receitaId);
        FraudeResponseDto response = criarResponse(fraude);

        when(fraudeRepository.findByReceitaId(receitaId)).thenReturn(List.of(fraude));
        when(fraudeMapper.toResponse(fraude)).thenReturn(response);

        List<FraudeResponseDto> resultado = fraudeService.findByReceitaId(receitaId);

        assertThat(resultado).containsExactly(response);
    }

    @Test
    @DisplayName("deve atualizar resolucao da fraude com sucesso")
    void deveAtualizarResolucaoComSucesso() {
        UUID id = UUID.randomUUID();
        Fraude fraude = criarFraude(id, UUID.randomUUID());
        FraudeResponseDto response = new FraudeResponseDto(
                id, fraude.getReceita().getId(), CategoriaFraude.RECEITA_FALSA,
                "Receita Falsa", 5, fraude.getDataDeteccao(), "Evidencia", true);

        when(fraudeRepository.findComDetalhesById(id)).thenReturn(Optional.of(fraude));
        when(fraudeRepository.save(fraude)).thenReturn(fraude);
        when(fraudeMapper.toResponse(fraude)).thenReturn(response);

        FraudeResponseDto resultado = fraudeService.atualizarResolucao(id, true);

        assertThat(resultado.resolvida()).isTrue();
        assertThat(fraude.getResolvida()).isTrue();
        verify(fraudeRepository).save(fraude);
    }

    private Fraude criarFraude(UUID id, UUID receitaId) {
        Receita receita = new Receita();
        receita.setId(receitaId);
        TipoFraude tipoFraude = new TipoFraude(UUID.randomUUID(), CategoriaFraude.RECEITA_FALSA, "Receita Falsa", 5);
        return new Fraude(id, receita, tipoFraude, LocalDateTime.now(), "Evidencia", false);
    }

    private FraudeResponseDto criarResponse(Fraude fraude) {
        return new FraudeResponseDto(
                fraude.getId(),
                fraude.getReceita().getId(),
                fraude.getTipoFraude().getCodigo(),
                fraude.getTipoFraude().getDescricao(),
                fraude.getTipoFraude().getSeveridade(),
                fraude.getDataDeteccao(),
                fraude.getDetalhesEvidencia(),
                fraude.getResolvida()
        );
    }
}
