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
import com.sysprotect.receitasmedicas.dto.request.CenarioTesteRequestDto;
import com.sysprotect.receitasmedicas.dto.response.CenarioTesteResponseDto;
import com.sysprotect.receitasmedicas.exception.RegistroNaoEncontradoException;
import com.sysprotect.receitasmedicas.mapper.CenarioTesteMapper;
import com.sysprotect.receitasmedicas.model.CenarioTeste;
import com.sysprotect.receitasmedicas.model.CondicaoTeste;
import com.sysprotect.receitasmedicas.repository.CenarioTesteRepository;
import com.sysprotect.receitasmedicas.repository.CondicaoTesteRepository;

@ExtendWith(MockitoExtension.class)
@DisplayName("Testes do CenarioTesteServiceImpl")
class CenarioTesteServiceImplTest {
    @Mock CenarioTesteRepository repository;
    @Mock CondicaoTesteRepository condicaoRepository;
    @Mock CenarioTesteMapper mapper;
    @InjectMocks CenarioTesteServiceImpl service;

    @Test @DisplayName("Lista cenários usando filtros opcionais")
    void findAllComFiltros() {
        // Arrange
        doAnswer(PredicateSpecificationTestSupport.emptyPageAfterEvaluatingSpecification())
                .when(repository).findBy(any(PredicateSpecification.class), any());
        // Act
        Page<CenarioTesteResponseDto> result = service.findAll(Pageable.unpaged(), UUID.randomUUID(), "fraude", true);
        // Assert
        assertThat(result).isEmpty();
        verify(repository).findBy(any(PredicateSpecification.class), any());
    }

    @Test @DisplayName("Cria cenário com condição existente")
    void createSucesso() {
        // Arrange
        UUID condicaoId = UUID.randomUUID();
        CenarioTesteRequestDto request = new CenarioTesteRequestDto(condicaoId, "Teste", "valor", true);
        CenarioTeste entity = new CenarioTeste();
        CenarioTeste saved = new CenarioTeste();
        CenarioTesteResponseDto expected = new CenarioTesteResponseDto(UUID.randomUUID(), condicaoId, "Teste", "valor", true);
        when(mapper.toModel(request)).thenReturn(entity);
        when(condicaoRepository.findById(condicaoId)).thenReturn(Optional.of(new CondicaoTeste()));
        when(repository.save(entity)).thenReturn(saved);
        when(mapper.toResponse(saved)).thenReturn(expected);
        // Act
        CenarioTesteResponseDto result = service.create(request);
        // Assert
        assertThat(result).isEqualTo(expected);
        assertThat(entity.getCondicaoTeste()).isNotNull();
    }

    @Test @DisplayName("Falha ao buscar cenário inexistente")
    void findByIdNaoEncontrado() {
        // Arrange
        UUID id = UUID.randomUUID();
        when(repository.findById(id)).thenReturn(Optional.empty());
        // Act & Assert
        assertThatThrownBy(() -> service.findById(id)).isInstanceOf(RegistroNaoEncontradoException.class);
    }

    @Test @DisplayName("Busca cenário existente")
    void findByIdSucesso() {
        // Arrange
        UUID id = UUID.randomUUID();
        CenarioTeste entity = new CenarioTeste();
        CenarioTesteResponseDto expected = new CenarioTesteResponseDto(id, null, "Nome", "Entrada", false);
        when(repository.findById(id)).thenReturn(Optional.of(entity));
        when(mapper.toResponse(entity)).thenReturn(expected);
        // Act
        CenarioTesteResponseDto result = service.findById(id);
        // Assert
        assertThat(result).isEqualTo(expected);
    }

    @Test @DisplayName("Atualiza cenário e sua condição associada")
    void updateSucesso() {
        // Arrange
        UUID id = UUID.randomUUID(), condicaoId = UUID.randomUUID();
        CenarioTeste entity = new CenarioTeste();
        CenarioTeste saved = new CenarioTeste();
        CenarioTesteRequestDto request = new CenarioTesteRequestDto(condicaoId, "Novo", "Entrada", false);
        CenarioTesteResponseDto expected = new CenarioTesteResponseDto(id, condicaoId, "Novo", "Entrada", false);
        when(repository.findById(id)).thenReturn(Optional.of(entity));
        when(condicaoRepository.findById(condicaoId)).thenReturn(Optional.of(new CondicaoTeste()));
        when(repository.save(entity)).thenReturn(saved);
        when(mapper.toResponse(saved)).thenReturn(expected);
        // Act
        CenarioTesteResponseDto result = service.update(id, request);
        // Assert
        assertThat(result).isEqualTo(expected);
        verify(mapper).updateModel(request, entity);
    }

    @Test @DisplayName("Exclui cenário existente")
    void deleteSucesso() {
        // Arrange
        UUID id = UUID.randomUUID();
        CenarioTeste entity = new CenarioTeste();
        when(repository.findById(id)).thenReturn(Optional.of(entity));
        // Act
        service.delete(id);
        // Assert
        verify(repository).delete(entity);
    }

    @Test
    @DisplayName("findAll ignora filtros nulos e nome em branco")
    void findAllIgnoraFiltrosAusentesOuEmBranco() {
        // Arrange
        doAnswer(PredicateSpecificationTestSupport.emptyPageAfterEvaluatingSpecification())
                .when(repository).findBy(any(PredicateSpecification.class), any());

        // Act
        Page<CenarioTesteResponseDto> semFiltros = service.findAll(Pageable.unpaged(), null, null, null);
        Page<CenarioTesteResponseDto> nomeEmBranco = service.findAll(Pageable.unpaged(), null, "   ", null);

        // Assert
        assertThat(semFiltros).isEmpty();
        assertThat(nomeEmBranco).isEmpty();
        verify(repository, times(2)).findBy(any(PredicateSpecification.class), any());
    }

}
