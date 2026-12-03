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
import com.sysprotect.receitasmedicas.dto.request.CondicaoTesteRequestDto;
import com.sysprotect.receitasmedicas.dto.response.CondicaoTesteResponseDto;
import com.sysprotect.receitasmedicas.exception.RegistroNaoEncontradoException;
import com.sysprotect.receitasmedicas.mapper.CondicaoTesteMapper;
import com.sysprotect.receitasmedicas.model.CondicaoTeste;
import com.sysprotect.receitasmedicas.model.TipoFraude;
import com.sysprotect.receitasmedicas.repository.CondicaoTesteRepository;
import com.sysprotect.receitasmedicas.repository.TipoFraudeRepository;

@ExtendWith(MockitoExtension.class)
@DisplayName("Testes do CondicaoTesteServiceImpl")
class CondicaoTesteServiceImplTest {
    @Mock CondicaoTesteRepository repository;
    @Mock TipoFraudeRepository tipoRepository;
    @Mock CondicaoTesteMapper mapper;
    @InjectMocks CondicaoTesteServiceImpl service;

    @Test @DisplayName("Lista condições usando filtros opcionais")
    void findAllComFiltros() {
        // Arrange
        doAnswer(PredicateSpecificationTestSupport.emptyPageAfterEvaluatingSpecification())
                .when(repository).findBy(any(PredicateSpecification.class), any());
        // Act
        Page<CondicaoTesteResponseDto> result = service.findAll(Pageable.unpaged(), UUID.randomUUID(), "crm", true);
        // Assert
        assertThat(result).isEmpty();
        verify(repository).findBy(any(PredicateSpecification.class), any());
    }

    @Test @DisplayName("Cria condição vinculada ao tipo de fraude")
    void createSucesso() {
        // Arrange
        UUID tipoId = UUID.randomUUID();
        CondicaoTesteRequestDto request = new CondicaoTesteRequestDto(tipoId, "crm", "EQ", "1", true);
        CondicaoTeste entity = new CondicaoTeste();
        CondicaoTeste saved = new CondicaoTeste();
        CondicaoTesteResponseDto expected = new CondicaoTesteResponseDto(UUID.randomUUID(), tipoId, null, "crm", "EQ", "1", true);
        when(mapper.toModel(request)).thenReturn(entity);
        when(tipoRepository.findById(tipoId)).thenReturn(Optional.of(new TipoFraude()));
        when(repository.save(entity)).thenReturn(saved);
        when(mapper.toResponse(saved)).thenReturn(expected);
        // Act
        CondicaoTesteResponseDto result = service.create(request);
        // Assert
        assertThat(result).isEqualTo(expected);
        assertThat(entity.getTipoFraude()).isNotNull();
    }

    @Test @DisplayName("Falha ao buscar condição inexistente")
    void findByIdNaoEncontrado() {
        // Arrange
        UUID id = UUID.randomUUID();
        when(repository.findById(id)).thenReturn(Optional.empty());
        // Act & Assert
        assertThatThrownBy(() -> service.findById(id)).isInstanceOf(RegistroNaoEncontradoException.class);
    }

    @Test @DisplayName("Busca condição existente")
    void findByIdSucesso() {
        // Arrange
        UUID id = UUID.randomUUID();
        CondicaoTeste entity = new CondicaoTeste();
        CondicaoTesteResponseDto expected = new CondicaoTesteResponseDto(id, null, null, "crm", "EQ", "1", true);
        when(repository.findById(id)).thenReturn(Optional.of(entity));
        when(mapper.toResponse(entity)).thenReturn(expected);
        // Act
        CondicaoTesteResponseDto result = service.findById(id);
        // Assert
        assertThat(result).isEqualTo(expected);
    }

    @Test @DisplayName("Atualiza condição e tipo de fraude associado")
    void updateSucesso() {
        // Arrange
        UUID id = UUID.randomUUID(), tipoId = UUID.randomUUID();
        CondicaoTeste entity = new CondicaoTeste();
        CondicaoTeste saved = new CondicaoTeste();
        CondicaoTesteRequestDto request = new CondicaoTesteRequestDto(tipoId, "crm", "EQ", "1", false);
        CondicaoTesteResponseDto expected = new CondicaoTesteResponseDto(id, tipoId, null, "crm", "EQ", "1", false);
        when(repository.findById(id)).thenReturn(Optional.of(entity));
        when(tipoRepository.findById(tipoId)).thenReturn(Optional.of(new TipoFraude()));
        when(repository.save(entity)).thenReturn(saved);
        when(mapper.toResponse(saved)).thenReturn(expected);
        // Act
        CondicaoTesteResponseDto result = service.update(id, request);
        // Assert
        assertThat(result).isEqualTo(expected);
        verify(mapper).updateModel(request, entity);
    }

    @Test @DisplayName("Exclui condição existente")
    void deleteSucesso() {
        // Arrange
        UUID id = UUID.randomUUID();
        CondicaoTeste entity = new CondicaoTeste();
        when(repository.findById(id)).thenReturn(Optional.of(entity));
        // Act
        service.delete(id);
        // Assert
        verify(repository).delete(entity);
    }

    @Test
    @DisplayName("findAll ignora filtros nulos e valores em branco")
    void findAllIgnoraFiltrosAusentesOuEmBranco() {
        // Arrange
        doAnswer(PredicateSpecificationTestSupport.emptyPageAfterEvaluatingSpecification())
                .when(repository).findBy(any(PredicateSpecification.class), any());

        // Act
        Page<CondicaoTesteResponseDto> semFiltros = service.findAll(Pageable.unpaged(), null, null, null);
        Page<CondicaoTesteResponseDto> textoEmBranco = service.findAll(Pageable.unpaged(), null, "   ", null);

        // Assert
        assertThat(semFiltros).isEmpty();
        assertThat(textoEmBranco).isEmpty();
        verify(repository, times(2)).findBy(any(PredicateSpecification.class), any());
    }

}
