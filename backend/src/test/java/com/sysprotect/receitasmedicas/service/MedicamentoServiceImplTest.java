package com.sysprotect.receitasmedicas.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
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

import com.sysprotect.receitasmedicas.dto.request.MedicamentoRequestDto;
import com.sysprotect.receitasmedicas.dto.response.MedicamentoResponseDto;
import com.sysprotect.receitasmedicas.exception.RegistroNaoEncontradoException;
import com.sysprotect.receitasmedicas.exception.RegraDeNegocioException;
import com.sysprotect.receitasmedicas.mapper.MedicamentoMapper;
import com.sysprotect.receitasmedicas.model.Medicamento;
import com.sysprotect.receitasmedicas.repository.MedicamentoRepository;
import com.sysprotect.receitasmedicas.repository.ReceitaItemRepository;

@ExtendWith(MockitoExtension.class)
class MedicamentoServiceImplTest {

    @Mock
    private MedicamentoRepository medicamentoRepository;

    @Mock
    private MedicamentoMapper medicamentoMapper;

    @Mock
    private ReceitaItemRepository receitaItemRepository;

    @InjectMocks
    private MedicamentoServiceImpl medicamentoService;

    @Test
    @DisplayName("deve listar medicamentos sem filtros")
    void deveListarMedicamentosSemFiltros() {
        Pageable pageable = Pageable.unpaged();
        Medicamento med = criarMedicamento(UUID.randomUUID());
        MedicamentoResponseDto response = criarResponse(med.getId());

        when(medicamentoRepository.findAll(pageable)).thenReturn(new PageImpl<>(List.of(med)));
        when(medicamentoMapper.toResponse(med)).thenReturn(response);

        Page<MedicamentoResponseDto> resultado = medicamentoService.findAll(pageable);

        assertThat(resultado.getContent()).containsExactly(response);
        verify(medicamentoRepository).findAll(pageable);
    }

    @Test
    @DisplayName("deve listar medicamentos aplicando filtros")
    void deveListarMedicamentosComFiltros() {
        Pageable pageable = Pageable.unpaged();
        Page<Medicamento> page = new PageImpl<>(List.of());
        doReturn(page).when(medicamentoRepository).findBy(any(PredicateSpecification.class), any());

        Page<MedicamentoResponseDto> resultado = medicamentoService.findAll(
                pageable, "Ritalina", "Metilfenidato", true, true);

        assertThat(resultado).isNotNull();
        verify(medicamentoRepository).findBy(any(PredicateSpecification.class), any());
    }

    @Test
    @DisplayName("deve buscar medicamento por id com sucesso")
    void deveBuscarMedicamentoPorIdComSucesso() {
        UUID id = UUID.randomUUID();
        Medicamento med = criarMedicamento(id);
        MedicamentoResponseDto response = criarResponse(id);

        when(medicamentoRepository.findById(id)).thenReturn(Optional.of(med));
        when(medicamentoMapper.toResponse(med)).thenReturn(response);

        MedicamentoResponseDto resultado = medicamentoService.findById(id);

        assertThat(resultado).isEqualTo(response);
    }

    @Test
    @DisplayName("deve lancar excecao quando medicamento nao encontrado")
    void deveLancarExcecaoQuandoMedicamentoNaoEncontrado() {
        UUID id = UUID.randomUUID();
        when(medicamentoRepository.findById(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> medicamentoService.findById(id))
                .isInstanceOf(RegistroNaoEncontradoException.class);
    }

    @Test
    @DisplayName("deve cadastrar medicamento com codigo anvisa valido")
    void deveCadastrarMedicamentoComSucesso() {
        UUID id = UUID.randomUUID();
        MedicamentoRequestDto dto = new MedicamentoRequestDto(
                "Ritalina", "1006800540011", "Metilfenidato", BigDecimal.valueOf(60), "mg", true, true);
        Medicamento model = new Medicamento();
        Medicamento saved = criarMedicamento(id);
        MedicamentoResponseDto response = criarResponse(id);

        when(medicamentoRepository.existsByCodigoAnvisa("1006800540011")).thenReturn(false);
        when(medicamentoMapper.toModel(dto)).thenReturn(model);
        when(medicamentoRepository.save(model)).thenReturn(saved);
        when(medicamentoMapper.toResponse(saved)).thenReturn(response);

        MedicamentoResponseDto resultado = medicamentoService.create(dto);

        assertThat(resultado).isEqualTo(response);
        verify(medicamentoRepository).save(model);
    }

    @Test
    @DisplayName("deve cadastrar medicamento sem codigo anvisa ignorando checagem de duplicidade")
    void deveCadastrarMedicamentoSemCodigoAnvisa() {
        UUID id = UUID.randomUUID();
        MedicamentoRequestDto dto = new MedicamentoRequestDto(
                "Dipirona", "   ", "Dipirona Sodica", BigDecimal.valueOf(4000), "mg", false, true);
        Medicamento model = new Medicamento();
        Medicamento saved = criarMedicamento(id);
        MedicamentoResponseDto response = criarResponse(id);

        when(medicamentoMapper.toModel(dto)).thenReturn(model);
        when(medicamentoRepository.save(model)).thenReturn(saved);
        when(medicamentoMapper.toResponse(saved)).thenReturn(response);

        MedicamentoResponseDto resultado = medicamentoService.create(dto);

        assertThat(resultado).isEqualTo(response);
        verify(medicamentoRepository, never()).existsByCodigoAnvisa(any());
    }

    @Test
    @DisplayName("deve impedir cadastro de medicamento com codigo anvisa duplicado")
    void deveLancarExcecaoQuandoCodigoAnvisaDuplicadoNaCriacao() {
        MedicamentoRequestDto dto = new MedicamentoRequestDto(
                "Ritalina", "1006800540011", "Metilfenidato", BigDecimal.valueOf(60), "mg", true, true);
        when(medicamentoRepository.existsByCodigoAnvisa("1006800540011")).thenReturn(true);

        assertThatThrownBy(() -> medicamentoService.create(dto))
                .isInstanceOf(RegraDeNegocioException.class);
        verify(medicamentoRepository, never()).save(any());
    }

    @Test
    @DisplayName("deve atualizar medicamento com sucesso")
    void deveAtualizarMedicamentoComSucesso() {
        UUID id = UUID.randomUUID();
        MedicamentoRequestDto dto = new MedicamentoRequestDto(
                "Ritalina 10mg", "1006800540011", "Metilfenidato", BigDecimal.valueOf(60), "mg", true, true);
        Medicamento existente = criarMedicamento(id);
        MedicamentoResponseDto response = criarResponse(id);

        when(medicamentoRepository.findById(id)).thenReturn(Optional.of(existente));
        when(medicamentoRepository.existsByCodigoAnvisaAndIdNot("1006800540011", id)).thenReturn(false);
        when(medicamentoRepository.save(existente)).thenReturn(existente);
        when(medicamentoMapper.toResponse(existente)).thenReturn(response);

        MedicamentoResponseDto resultado = medicamentoService.update(id, dto);

        assertThat(resultado).isEqualTo(response);
        verify(medicamentoMapper).updateModel(dto, existente);
        verify(medicamentoRepository).save(existente);
    }

    @Test
    @DisplayName("deve impedir atualizacao quando codigo anvisa pertence a outro medicamento")
    void deveLancarExcecaoQuandoCodigoAnvisaDuplicadoNaAtualizacao() {
        UUID id = UUID.randomUUID();
        MedicamentoRequestDto dto = new MedicamentoRequestDto(
                "Ritalina", "9999999999999", "Metilfenidato", BigDecimal.valueOf(60), "mg", true, true);
        when(medicamentoRepository.findById(id)).thenReturn(Optional.of(criarMedicamento(id)));
        when(medicamentoRepository.existsByCodigoAnvisaAndIdNot("9999999999999", id)).thenReturn(true);

        assertThatThrownBy(() -> medicamentoService.update(id, dto))
                .isInstanceOf(RegraDeNegocioException.class);
    }

    @Test
    @DisplayName("deve excluir medicamento sem itens vinculados com sucesso")
    void deveExcluirMedicamentoComSucesso() {
        UUID id = UUID.randomUUID();
        Medicamento med = criarMedicamento(id);

        when(medicamentoRepository.findById(id)).thenReturn(Optional.of(med));
        when(receitaItemRepository.existsByMedicamentoId(id)).thenReturn(false);

        medicamentoService.delete(id);

        verify(medicamentoRepository).delete(med);
    }

    @Test
    @DisplayName("deve impedir exclusao de medicamento vinculado a receitas")
    void deveImpedirExclusaoQuandoMedicamentoPossuirReceitas() {
        UUID id = UUID.randomUUID();
        Medicamento med = criarMedicamento(id);

        when(medicamentoRepository.findById(id)).thenReturn(Optional.of(med));
        when(receitaItemRepository.existsByMedicamentoId(id)).thenReturn(true);

        assertThatThrownBy(() -> medicamentoService.delete(id))
                .isInstanceOf(RegraDeNegocioException.class);
        verify(medicamentoRepository, never()).delete(any(Medicamento.class));
    }

    private Medicamento criarMedicamento(UUID id) {
        return new Medicamento(id, "Ritalina", "1006800540011", "Metilfenidato",
                BigDecimal.valueOf(60), "mg", true, true);
    }

    private MedicamentoResponseDto criarResponse(UUID id) {
        return new MedicamentoResponseDto(id, "Ritalina", "1006800540011", "Metilfenidato",
                BigDecimal.valueOf(60), "mg", true, true);
    }
}
