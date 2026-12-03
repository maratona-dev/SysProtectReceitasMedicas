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
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.PredicateSpecification;

import com.sysprotect.receitasmedicas.dto.request.MedicamentoRequestDto;
import com.sysprotect.receitasmedicas.dto.response.MedicamentoResponseDto;
import com.sysprotect.receitasmedicas.exception.RegistroNaoEncontradoException;
import com.sysprotect.receitasmedicas.exception.RegraDeNegocioException;
import com.sysprotect.receitasmedicas.mapper.MedicamentoMapper;
import com.sysprotect.receitasmedicas.model.Medicamento;
import com.sysprotect.receitasmedicas.repository.MedicamentoRepository;

@ExtendWith(MockitoExtension.class)
class MedicamentoServiceImplTest {

    @Mock
    private MedicamentoRepository repository;

    @Mock
    private MedicamentoMapper mapper;

    @InjectMocks
    private MedicamentoServiceImpl service;

    @Test
    void findAllMapsThePageAndEvaluatesFilters() {
        Pageable pageable = Pageable.unpaged();
        Medicamento medicamento = new Medicamento();
        MedicamentoResponseDto response = response(UUID.randomUUID());
        when(repository.findAll(pageable)).thenReturn(new PageImpl<>(List.of(medicamento)));
        when(mapper.toResponse(medicamento)).thenReturn(response);
        doAnswer(PredicateSpecificationTestSupport.emptyPageAfterEvaluatingSpecification())
                .when(repository).findBy(any(PredicateSpecification.class), any());

        assertThat(service.findAll(pageable).getContent()).containsExactly(response);
        assertThat(service.findAll(pageable, " Aspirina ", " acido ", true, false)).isEmpty();
        assertThat(service.findAll(pageable, " ", null, null, null)).isEmpty();
    }

    @Test
    void findByIdReturnsTheMedicineAndRejectsMissingId() {
        UUID id = UUID.randomUUID();
        Medicamento medicamento = new Medicamento();
        MedicamentoResponseDto response = response(id);
        when(repository.findById(id)).thenReturn(Optional.of(medicamento), Optional.empty());
        when(mapper.toResponse(medicamento)).thenReturn(response);

        assertThat(service.findById(id)).isEqualTo(response);
        assertThatThrownBy(() -> service.findById(id))
                .isInstanceOf(RegistroNaoEncontradoException.class);
    }

    @Test
    void createTrimsFieldsAndAllowsBlankAnvisaCode() {
        MedicamentoRequestDto request = new MedicamentoRequestDto(
                " Aspirina ", "  ", " Acido acetilsalicilico ", null, " mg ", false, true);
        MedicamentoRequestDto normalized = new MedicamentoRequestDto(
                "Aspirina", null, "Acido acetilsalicilico", null, "mg", false, true);
        Medicamento medicamento = new Medicamento();
        MedicamentoResponseDto response = response(UUID.randomUUID());
        when(mapper.toModel(normalized)).thenReturn(medicamento);
        when(repository.save(medicamento)).thenReturn(medicamento);
        when(mapper.toResponse(medicamento)).thenReturn(response);

        assertThat(service.create(request)).isEqualTo(response);

        verify(repository, never()).existsByCodigoAnvisa(any());
        verify(mapper).toModel(normalized);
    }

    @Test
    void createRejectsDuplicateAnvisaCode() {
        MedicamentoRequestDto request = request(" ANVISA-1 ");
        when(repository.existsByCodigoAnvisa("ANVISA-1")).thenReturn(true);

        assertThatThrownBy(() -> service.create(request))
                .isInstanceOf(RegraDeNegocioException.class);

        verify(repository, never()).save(any(Medicamento.class));
    }

    @Test
    void updateChecksUniquenessExceptForCurrentMedicine() {
        UUID id = UUID.randomUUID();
        MedicamentoRequestDto request = request(" ANVISA-2 ");
        MedicamentoRequestDto normalized = request("ANVISA-2");
        Medicamento medicamento = new Medicamento();
        MedicamentoResponseDto response = response(id);
        when(repository.findById(id)).thenReturn(Optional.of(medicamento));
        when(repository.existsByCodigoAnvisaAndIdNot("ANVISA-2", id)).thenReturn(false);
        when(repository.save(medicamento)).thenReturn(medicamento);
        when(mapper.toResponse(medicamento)).thenReturn(response);

        assertThat(service.update(id, request)).isEqualTo(response);

        verify(mapper).updateModel(normalized, medicamento);
    }

    @Test
    void updateRejectsDuplicateCodeAndDeleteHandlesMissingMedicine() {
        UUID id = UUID.randomUUID();
        Medicamento medicamento = new Medicamento();
        when(repository.findById(id)).thenReturn(Optional.of(medicamento), Optional.empty());
        when(repository.existsByCodigoAnvisaAndIdNot("ANVISA-1", id)).thenReturn(true);

        assertThatThrownBy(() -> service.update(id, request("ANVISA-1")))
                .isInstanceOf(RegraDeNegocioException.class);
        assertThatThrownBy(() -> service.delete(id))
                .isInstanceOf(RegistroNaoEncontradoException.class);

        verify(repository, never()).save(any(Medicamento.class));
    }

    @Test
    void deleteRemovesExistingMedicine() {
        UUID id = UUID.randomUUID();
        Medicamento medicamento = new Medicamento();
        when(repository.findById(id)).thenReturn(Optional.of(medicamento));

        service.delete(id);

        verify(repository).delete(medicamento);
    }

    private static MedicamentoRequestDto request(String anvisa) {
        return new MedicamentoRequestDto("Medicamento", anvisa, "Principio", null, null, false, true);
    }

    private static MedicamentoResponseDto response(UUID id) {
        return new MedicamentoResponseDto(id, "Medicamento", "ANVISA-1", "Principio", null, null, false, true);
    }
}
