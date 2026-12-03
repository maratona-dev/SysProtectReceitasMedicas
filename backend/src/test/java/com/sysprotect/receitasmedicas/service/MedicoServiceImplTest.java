package com.sysprotect.receitasmedicas.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.PredicateSpecification;

import com.sysprotect.receitasmedicas.dto.request.MedicoRequestDto;
import com.sysprotect.receitasmedicas.dto.response.MedicoResponseDto;
import com.sysprotect.receitasmedicas.exception.RegistroNaoEncontradoException;
import com.sysprotect.receitasmedicas.exception.RegraDeNegocioException;
import com.sysprotect.receitasmedicas.mapper.MedicoMapper;
import com.sysprotect.receitasmedicas.model.Medico;
import com.sysprotect.receitasmedicas.repository.MedicoRepository;

@ExtendWith(MockitoExtension.class)
class MedicoServiceImplTest {

    @Mock
    private MedicoRepository repository;

    @Mock
    private MedicoMapper mapper;

    @InjectMocks
    private MedicoServiceImpl service;

    @Test
    void findAllMapsThePage() {
        Pageable pageable = Pageable.unpaged();
        Medico medico = new Medico();
        MedicoResponseDto response = response(UUID.randomUUID());
        when(repository.findAll(pageable)).thenReturn(new PageImpl<>(List.of(medico)));
        when(mapper.toResponse(medico)).thenReturn(response);

        assertThat(service.findAll(pageable).getContent()).containsExactly(response);
    }

    @Test
    void findAllEvaluatesProvidedFiltersAndIgnoresBlankValues() {
        Pageable pageable = Pageable.unpaged();
        doAnswer(PredicateSpecificationTestSupport.emptyPageAfterEvaluatingSpecification())
                .when(repository).findBy(any(PredicateSpecification.class), any());

        assertThat(service.findAll(pageable, " Ana ", " 123 ", " sp ", true)).isEmpty();
        assertThat(service.findAll(pageable, "  ", null, null, null)).isEmpty();

        verify(repository, org.mockito.Mockito.times(2))
                .findBy(any(PredicateSpecification.class), any());
    }

    @Test
    void findByIdMapsTheFoundDoctor() {
        UUID id = UUID.randomUUID();
        Medico medico = new Medico();
        MedicoResponseDto response = response(id);
        when(repository.findById(id)).thenReturn(Optional.of(medico));
        when(mapper.toResponse(medico)).thenReturn(response);

        assertThat(service.findById(id)).isEqualTo(response);
    }

    @Test
    void findByIdRejectsMissingDoctor() {
        UUID id = UUID.randomUUID();
        when(repository.findById(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.findById(id))
                .isInstanceOf(RegistroNaoEncontradoException.class);
    }

    @Test
    void createNormalizesFieldsBeforeSaving() {
        MedicoRequestDto request = new MedicoRequestDto(" Ana Silva ", " 123 ", " sp ", " Cardio ", true);
        MedicoRequestDto normalized = new MedicoRequestDto("Ana Silva", "123", "SP", "Cardio", true);
        Medico medico = new Medico();
        MedicoResponseDto response = response(UUID.randomUUID());
        when(repository.existsByCrmAndUfCrm("123", "SP")).thenReturn(false);
        when(mapper.toModel(normalized)).thenReturn(medico);
        when(repository.save(medico)).thenReturn(medico);
        when(mapper.toResponse(medico)).thenReturn(response);

        assertThat(service.create(request)).isEqualTo(response);

        verify(mapper).toModel(normalized);
    }

    @Test
    void createRejectsDuplicateCrmAndState() {
        MedicoRequestDto request = new MedicoRequestDto("Ana", "123", "SP", null, true);
        when(repository.existsByCrmAndUfCrm("123", "SP")).thenReturn(true);

        assertThatThrownBy(() -> service.create(request))
                .isInstanceOf(RegraDeNegocioException.class);

        verify(repository, never()).save(any(Medico.class));
    }

    @Test
    void updateNormalizesAndSavesTheExistingDoctor() {
        UUID id = UUID.randomUUID();
        MedicoRequestDto request = new MedicoRequestDto(" Ana Silva ", " 456 ", " rj ", null, false);
        MedicoRequestDto normalized = new MedicoRequestDto("Ana Silva", "456", "RJ", null, false);
        Medico medico = new Medico();
        MedicoResponseDto response = response(id);
        when(repository.findById(id)).thenReturn(Optional.of(medico));
        when(repository.existsByCrmAndUfCrmAndIdNot("456", "RJ", id)).thenReturn(false);
        when(repository.save(medico)).thenReturn(medico);
        when(mapper.toResponse(medico)).thenReturn(response);

        assertThat(service.update(id, request)).isEqualTo(response);

        verify(mapper).updateModel(normalized, medico);
        verify(repository).save(medico);
    }

    @Test
    void updateRejectsDuplicateCrmAndState() {
        UUID id = UUID.randomUUID();
        MedicoRequestDto request = new MedicoRequestDto("Ana", "123", "SP", null, true);
        when(repository.findById(id)).thenReturn(Optional.of(new Medico()));
        when(repository.existsByCrmAndUfCrmAndIdNot("123", "SP", id)).thenReturn(true);

        assertThatThrownBy(() -> service.update(id, request))
                .isInstanceOf(RegraDeNegocioException.class);

        verify(repository, never()).save(any(Medico.class));
    }

    @Test
    void deleteRemovesExistingDoctorAndRejectsMissingOne() {
        UUID id = UUID.randomUUID();
        Medico medico = new Medico();
        when(repository.findById(id)).thenReturn(Optional.of(medico), Optional.empty());

        service.delete(id);

        verify(repository).delete(medico);
        assertThatThrownBy(() -> service.delete(id))
                .isInstanceOf(RegistroNaoEncontradoException.class);
    }

    private static MedicoResponseDto response(UUID id) {
        return new MedicoResponseDto(id, "Ana Silva", "123", "SP", "Cardiologia", true);
    }
}
