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
import java.util.Set;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.PredicateSpecification;

import com.sysprotect.receitasmedicas.dto.request.UnidadeGestoraRequestDto;
import com.sysprotect.receitasmedicas.exception.RegistroNaoEncontradoException;
import com.sysprotect.receitasmedicas.exception.RegraDeNegocioException;
import com.sysprotect.receitasmedicas.model.AppUser;
import com.sysprotect.receitasmedicas.model.UnidadeGestora;
import com.sysprotect.receitasmedicas.repository.AppUserRepository;
import com.sysprotect.receitasmedicas.repository.UnidadeGestoraRepository;

@ExtendWith(MockitoExtension.class)
class UnidadeGestoraServiceImplTest {

    @Mock
    private UnidadeGestoraRepository repository;

    @Mock
    private AppUserRepository userRepository;

    @InjectMocks
    private UnidadeGestoraServiceImpl service;

    @Test
    void findAllEvaluatesFiltersAndBlankValues() {
        doAnswer(PredicateSpecificationTestSupport.emptyPageAfterEvaluatingSpecification())
                .when(repository).findBy(any(PredicateSpecification.class), any());

        assertThat(service.findAll(Pageable.unpaged(), " UG ", " Unidade ", true)).isEmpty();
        assertThat(service.findAll(Pageable.unpaged(), " ", null, null)).isEmpty();

        verify(repository, org.mockito.Mockito.times(2))
                .findBy(any(PredicateSpecification.class), any());
    }

    @Test
    void createTrimsFieldsAndDefaultsActiveToTrue() {
        when(repository.existsByCodigo("UG-1")).thenReturn(false);
        when(repository.existsByNome("Unidade Um")).thenReturn(false);
        when(repository.save(any(UnidadeGestora.class))).thenAnswer(invocation -> invocation.getArgument(0));

        var response = service.create(new UnidadeGestoraRequestDto(" UG-1 ", " Unidade Um ", "Descricao", null));

        assertThat(response.codigo()).isEqualTo("UG-1");
        assertThat(response.nome()).isEqualTo("Unidade Um");
        assertThat(response.ativo()).isTrue();
        ArgumentCaptor<UnidadeGestora> captor = ArgumentCaptor.forClass(UnidadeGestora.class);
        verify(repository).save(captor.capture());
        assertThat(captor.getValue().getDescricao()).isEqualTo("Descricao");
    }

    @Test
    void createRejectsDuplicateCodeAndName() {
        when(repository.existsByCodigo("UG-1")).thenReturn(true);

        assertThatThrownBy(() -> service.create(new UnidadeGestoraRequestDto("UG-1", "Unidade", null, true)))
                .isInstanceOf(RegraDeNegocioException.class);

        when(repository.existsByCodigo("UG-2")).thenReturn(false);
        when(repository.existsByNome("Unidade")).thenReturn(true);
        assertThatThrownBy(() -> service.create(new UnidadeGestoraRequestDto("UG-2", "Unidade", null, true)))
                .isInstanceOf(RegraDeNegocioException.class);
        verify(repository, never()).save(any(UnidadeGestora.class));
    }

    @Test
    void updateNormalizesAndSavesExistingUnit() {
        UUID id = UUID.randomUUID();
        UnidadeGestora unidade = new UnidadeGestora();
        when(repository.findById(id)).thenReturn(Optional.of(unidade));
        when(repository.existsByCodigoAndIdNot("UG-1", id)).thenReturn(false);
        when(repository.existsByNomeAndIdNot("Unidade Um", id)).thenReturn(false);
        when(repository.save(unidade)).thenReturn(unidade);

        var response = service.update(
                id, new UnidadeGestoraRequestDto(" UG-1 ", " Unidade Um ", "Atualizada", false));

        assertThat(response.codigo()).isEqualTo("UG-1");
        assertThat(response.ativo()).isFalse();
        assertThat(unidade.getDescricao()).isEqualTo("Atualizada");
    }

    @Test
    void updateRejectsDuplicateAndMissingUnits() {
        UUID id = UUID.randomUUID();
        when(repository.findById(id)).thenReturn(Optional.of(new UnidadeGestora()), Optional.empty());
        when(repository.existsByCodigoAndIdNot("UG-1", id)).thenReturn(true);

        assertThatThrownBy(() -> service.update(
                id, new UnidadeGestoraRequestDto("UG-1", "Unidade", null, true)))
                .isInstanceOf(RegraDeNegocioException.class);
        assertThatThrownBy(() -> service.findById(id))
                .isInstanceOf(RegistroNaoEncontradoException.class);

        verify(repository, never()).save(any(UnidadeGestora.class));
    }

    @Test
    void findAvailableForUserReturnsOnlyActiveAssignedUnits() {
        UnidadeGestora active = unit(UUID.randomUUID(), "UG-A", "Ativa", true);
        UnidadeGestora inactive = unit(UUID.randomUUID(), "UG-I", "Inativa", false);
        AppUser user = new AppUser();
        user.setUnidadesGestoras(Set.of(active, inactive));
        when(userRepository.findByUsername("user")).thenReturn(Optional.of(user));

        var options = service.findAvailableForUser("user");

        assertThat(options).hasSize(1);
        assertThat(options.get(0).id()).isEqualTo(active.getId());
        assertThat(options.get(0).detail()).isEqualTo("UG-A");
    }

    @Test
    void findAvailableForUnknownUserFails() {
        when(userRepository.findByUsername("missing")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.findAvailableForUser("missing"))
                .isInstanceOf(RegistroNaoEncontradoException.class);
    }

    private static UnidadeGestora unit(UUID id, String codigo, String nome, boolean ativo) {
        UnidadeGestora unidade = new UnidadeGestora();
        unidade.setId(id);
        unidade.setCodigo(codigo);
        unidade.setNome(nome);
        unidade.setAtivo(ativo);
        return unidade;
    }
}
