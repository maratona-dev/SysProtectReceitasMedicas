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

import com.sysprotect.receitasmedicas.dto.request.MedicoRequestDto;
import com.sysprotect.receitasmedicas.dto.response.MedicoResponseDto;
import com.sysprotect.receitasmedicas.exception.RegistroNaoEncontradoException;
import com.sysprotect.receitasmedicas.exception.RegraDeNegocioException;
import com.sysprotect.receitasmedicas.mapper.MedicoMapper;
import com.sysprotect.receitasmedicas.model.Medico;
import com.sysprotect.receitasmedicas.repository.MedicoRepository;
import com.sysprotect.receitasmedicas.repository.ReceitaRepository;

@ExtendWith(MockitoExtension.class)
class MedicoServiceImplTest {

    @Mock
    private MedicoRepository medicoRepository;

    @Mock
    private MedicoMapper medicoMapper;

    @Mock
    private ReceitaRepository receitaRepository;

    @InjectMocks
    private MedicoServiceImpl medicoService;

    @Test
    @DisplayName("deve listar medicos sem filtros")
    void deveListarMedicosSemFiltros() {
        Pageable pageable = Pageable.unpaged();
        Medico medico = new Medico(UUID.randomUUID(), "Dr. Joao", "1234", "CE", "Clinica", true);
        MedicoResponseDto response = new MedicoResponseDto(medico.getId(), "Dr. Joao", "1234", "CE", "Clinica", true);

        when(medicoRepository.findAll(pageable)).thenReturn(new PageImpl<>(List.of(medico)));
        when(medicoMapper.toResponse(medico)).thenReturn(response);

        Page<MedicoResponseDto> resultado = medicoService.findAll(pageable);

        assertThat(resultado.getContent()).containsExactly(response);
        verify(medicoRepository).findAll(pageable);
    }

    @Test
    @DisplayName("deve listar medicos aplicando filtros")
    void deveListarMedicosComFiltros() {
        Pageable pageable = Pageable.unpaged();
        Page<Medico> page = new PageImpl<>(List.of());
        doReturn(page).when(medicoRepository).findBy(any(PredicateSpecification.class), any());

        Page<MedicoResponseDto> resultado = medicoService.findAll(pageable, "Joao", "1234", "ce", true);

        assertThat(resultado).isNotNull();
        verify(medicoRepository).findBy(any(PredicateSpecification.class), any());
    }

    @Test
    @DisplayName("deve buscar medico por id com sucesso")
    void deveBuscarMedicoPorIdComSucesso() {
        UUID id = UUID.randomUUID();
        Medico medico = new Medico(id, "Dr. Joao", "1234", "CE", "Clinica", true);
        MedicoResponseDto response = new MedicoResponseDto(id, "Dr. Joao", "1234", "CE", "Clinica", true);

        when(medicoRepository.findById(id)).thenReturn(Optional.of(medico));
        when(medicoMapper.toResponse(medico)).thenReturn(response);

        MedicoResponseDto resultado = medicoService.findById(id);

        assertThat(resultado).isEqualTo(response);
    }

    @Test
    @DisplayName("deve lancar excecao quando medico nao encontrado")
    void deveLancarExcecaoQuandoMedicoNaoEncontrado() {
        UUID id = UUID.randomUUID();
        when(medicoRepository.findById(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> medicoService.findById(id))
                .isInstanceOf(RegistroNaoEncontradoException.class);
    }

    @Test
    @DisplayName("deve cadastrar medico com sucesso")
    void deveCadastrarMedicoComSucesso() {
        UUID id = UUID.randomUUID();
        MedicoRequestDto dto = new MedicoRequestDto("Dr. Joao", "1234", "CE", "Clinica", true);
        Medico model = new Medico();
        Medico saved = new Medico(id, "Dr. Joao", "1234", "CE", "Clinica", true);
        MedicoResponseDto response = new MedicoResponseDto(id, "Dr. Joao", "1234", "CE", "Clinica", true);

        when(medicoRepository.existsByCrmAndUfCrm("1234", "CE")).thenReturn(false);
        when(medicoMapper.toModel(dto)).thenReturn(model);
        when(medicoRepository.save(model)).thenReturn(saved);
        when(medicoMapper.toResponse(saved)).thenReturn(response);

        MedicoResponseDto resultado = medicoService.create(dto);

        assertThat(resultado).isEqualTo(response);
        verify(medicoRepository).save(model);
    }

    @Test
    @DisplayName("deve impedir cadastro de medico com crm e uf duplicados")
    void deveLancarExcecaoQuandoCrmEUfDuplicadosNaCriacao() {
        MedicoRequestDto dto = new MedicoRequestDto("Dr. Joao", "1234", "CE", "Clinica", true);
        when(medicoRepository.existsByCrmAndUfCrm("1234", "CE")).thenReturn(true);

        assertThatThrownBy(() -> medicoService.create(dto))
                .isInstanceOf(RegraDeNegocioException.class);
        verify(medicoRepository, never()).save(any());
    }

    @Test
    @DisplayName("deve atualizar medico com sucesso")
    void deveAtualizarMedicoComSucesso() {
        UUID id = UUID.randomUUID();
        MedicoRequestDto dto = new MedicoRequestDto("Dr. Joao Novo", "1234", "CE", "Psiquiatria", true);
        Medico existente = new Medico(id, "Dr. Joao", "1234", "CE", "Clinica", true);
        MedicoResponseDto response = new MedicoResponseDto(id, "Dr. Joao Novo", "1234", "CE", "Psiquiatria", true);

        when(medicoRepository.findById(id)).thenReturn(Optional.of(existente));
        when(medicoRepository.existsByCrmAndUfCrmAndIdNot("1234", "CE", id)).thenReturn(false);
        when(medicoRepository.save(existente)).thenReturn(existente);
        when(medicoMapper.toResponse(existente)).thenReturn(response);

        MedicoResponseDto resultado = medicoService.update(id, dto);

        assertThat(resultado).isEqualTo(response);
        verify(medicoMapper).updateModel(dto, existente);
        verify(medicoRepository).save(existente);
    }

    @Test
    @DisplayName("deve impedir atualizacao quando crm e uf pertencem a outro medico")
    void deveLancarExcecaoQuandoCrmEUfDuplicadosNaAtualizacao() {
        UUID id = UUID.randomUUID();
        MedicoRequestDto dto = new MedicoRequestDto("Dr. Joao", "9999", "SP", "Clinica", true);
        Medico existente = new Medico(id, "Dr. Joao", "1234", "CE", "Clinica", true);

        when(medicoRepository.findById(id)).thenReturn(Optional.of(existente));
        when(medicoRepository.existsByCrmAndUfCrmAndIdNot("9999", "SP", id)).thenReturn(true);

        assertThatThrownBy(() -> medicoService.update(id, dto))
                .isInstanceOf(RegraDeNegocioException.class);
        verify(medicoRepository, never()).save(any());
    }

    @Test
    @DisplayName("deve excluir medico sem receitas com sucesso")
    void deveExcluirMedicoComSucesso() {
        UUID id = UUID.randomUUID();
        Medico medico = new Medico(id, "Dr. Joao", "1234", "CE", "Clinica", true);

        when(medicoRepository.findById(id)).thenReturn(Optional.of(medico));
        when(receitaRepository.existsByMedicoId(id)).thenReturn(false);

        medicoService.delete(id);

        verify(medicoRepository).delete(medico);
    }

    @Test
    @DisplayName("deve impedir exclusao de medico com receitas vinculadas")
    void deveImpedirExclusaoQuandoMedicoPossuirReceitas() {
        UUID id = UUID.randomUUID();
        Medico medico = new Medico(id, "Dr. Joao", "1234", "CE", "Clinica", true);

        when(medicoRepository.findById(id)).thenReturn(Optional.of(medico));
        when(receitaRepository.existsByMedicoId(id)).thenReturn(true);

        assertThatThrownBy(() -> medicoService.delete(id))
                .isInstanceOf(RegraDeNegocioException.class);
        verify(medicoRepository, never()).delete(any(Medico.class));
    }
}
