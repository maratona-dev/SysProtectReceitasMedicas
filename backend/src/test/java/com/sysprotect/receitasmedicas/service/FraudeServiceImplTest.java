package com.sysprotect.receitasmedicas.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.PredicateSpecification;
import com.sysprotect.receitasmedicas.dto.response.FraudeResponseDto;
import com.sysprotect.receitasmedicas.enums.CategoriaFraude;
import com.sysprotect.receitasmedicas.exception.RegistroNaoEncontradoException;
import com.sysprotect.receitasmedicas.mapper.FraudeMapper;
import com.sysprotect.receitasmedicas.model.Fraude;
import com.sysprotect.receitasmedicas.repository.FraudeRepository;

@ExtendWith(MockitoExtension.class)
@DisplayName("Testes do FraudeServiceImpl")
class FraudeServiceImplTest {
    @Mock FraudeRepository repository;
    @Mock FraudeMapper mapper;
    @InjectMocks FraudeServiceImpl service;

    @Test @DisplayName("Lista fraudes paginadas com filtros")
    void findAllComFiltros() {
        // Arrange
        doAnswer(PredicateSpecificationTestSupport.emptyPageAfterEvaluatingSpecification())
                .when(repository).findBy(any(PredicateSpecification.class), any());
        // Act
        Page<FraudeResponseDto> result = service.findAll(Pageable.unpaged(), UUID.randomUUID(), CategoriaFraude.RECEITA_VENCIDA, false);
        // Assert
        assertThat(result).isEmpty();
        verify(repository).findBy(any(PredicateSpecification.class), any());
    }

    @Test @DisplayName("Atualiza situação de resolução da fraude")
    void atualizarResolucao() {
        // Arrange
        UUID id = UUID.randomUUID();
        Fraude entity = new Fraude();
        when(repository.findById(id)).thenReturn(Optional.of(entity));
        when(repository.save(entity)).thenReturn(entity);
        FraudeResponseDto expected = new FraudeResponseDto(id, null, null, null, null, null, null, true);
        when(mapper.toResponse(entity)).thenReturn(expected);
        // Act
        FraudeResponseDto result = service.atualizarResolucao(id, true);
        // Assert
        assertThat(result.resolvida()).isTrue();
        assertThat(entity.getResolvida()).isTrue();
    }

    @Test @DisplayName("Falha ao consultar fraude inexistente")
    void findByIdNaoEncontrado() {
        // Arrange
        UUID id = UUID.randomUUID();
        when(repository.findById(id)).thenReturn(Optional.empty());
        // Act & Assert
        assertThatThrownBy(() -> service.findById(id)).isInstanceOf(RegistroNaoEncontradoException.class);
    }

    @Test @DisplayName("Busca fraude existente")
    void findByIdSucesso() {
        // Arrange
        UUID id = UUID.randomUUID();
        Fraude entity = new Fraude();
        FraudeResponseDto expected = new FraudeResponseDto(id, null, null, null, null, null, null, false);
        when(repository.findById(id)).thenReturn(Optional.of(entity));
        when(mapper.toResponse(entity)).thenReturn(expected);
        // Act
        FraudeResponseDto result = service.findById(id);
        // Assert
        assertThat(result).isEqualTo(expected);
    }

    @Test @DisplayName("Lista fraudes vinculadas a uma receita")
    void findByReceitaId() {
        // Arrange
        UUID receitaId = UUID.randomUUID();
        Fraude entity = new Fraude();
        FraudeResponseDto response = new FraudeResponseDto(UUID.randomUUID(), receitaId, null, null, null, null, null, false);
        when(repository.findByReceitaIdOrderByDataDeteccaoAsc(receitaId)).thenReturn(java.util.List.of(entity));
        when(mapper.toResponse(entity)).thenReturn(response);
        // Act
        var result = service.findByReceitaId(receitaId);
        // Assert
        assertThat(result).containsExactly(response);
        verify(repository).findByReceitaIdOrderByDataDeteccaoAsc(receitaId);
    }

    @Test
    @DisplayName("findAll sem filtros retorna pagina vazia")
    void findAllSemFiltros() {
        // Arrange
        doAnswer(PredicateSpecificationTestSupport.emptyPageAfterEvaluatingSpecification())
                .when(repository).findBy(any(PredicateSpecification.class), any());

        // Act
        Page<FraudeResponseDto> result = service.findAll(Pageable.unpaged(), null, null, null);

        // Assert
        assertThat(result).isEmpty();
        verify(repository).findBy(any(PredicateSpecification.class), any());
    }

}
