package com.sysprotect.receitasmedicas.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.doAnswer;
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
import org.springframework.security.crypto.password.PasswordEncoder;

import com.sysprotect.receitasmedicas.dto.request.UsuarioCreateRequestDto;
import com.sysprotect.receitasmedicas.dto.request.UsuarioUpdateRequestDto;
import com.sysprotect.receitasmedicas.exception.RegraDeNegocioException;
import com.sysprotect.receitasmedicas.model.AppUser;
import com.sysprotect.receitasmedicas.model.RoleModel;
import com.sysprotect.receitasmedicas.model.UnidadeGestora;
import com.sysprotect.receitasmedicas.repository.AppUserRepository;
import com.sysprotect.receitasmedicas.repository.RoleRepository;
import com.sysprotect.receitasmedicas.repository.UnidadeGestoraRepository;

@ExtendWith(MockitoExtension.class)
class UsuarioServiceImplTest {

    @Mock
    private AppUserRepository userRepository;

    @Mock
    private RoleRepository roleRepository;

    @Mock
    private UnidadeGestoraRepository unidadeRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UsuarioServiceImpl service;

    @Test
    void hashesPasswordAndReturnsSafeUserDetails() {
        UUID roleId = UUID.randomUUID();
        UUID unitId = UUID.randomUUID();
        RoleModel role = new RoleModel("ROLE_USER");
        role.setId(roleId);
        UnidadeGestora unit = new UnidadeGestora();
        unit.setId(unitId);
        unit.setCodigo("UG-TEST");
        unit.setNome("Unidade Teste");
        unit.setAtivo(true);

        when(userRepository.existsByUsername("new-user")).thenReturn(false);
        when(passwordEncoder.encode("senha-segura")).thenReturn("bcrypt-hash");
        when(roleRepository.findAllByIdInAndEnabledTrue(Set.of(roleId))).thenReturn(List.of(role));
        when(unidadeRepository.findAllByIdInAndAtivoTrue(Set.of(unitId))).thenReturn(List.of(unit));
        when(userRepository.save(any(AppUser.class))).thenAnswer(invocation -> invocation.getArgument(0));

        var response = service.create(new UsuarioCreateRequestDto(
                "new-user", "senha-segura", "Novo Usuário", true, Set.of(roleId), Set.of(unitId)));

        ArgumentCaptor<AppUser> captor = ArgumentCaptor.forClass(AppUser.class);
        verify(userRepository).save(captor.capture());
        assertThat(captor.getValue().getPassword()).isEqualTo("bcrypt-hash");
        assertThat(response.username()).isEqualTo("new-user");
        assertThat(response.roles()).extracting("name").containsExactly("ROLE_USER");
        assertThat(response.unidadesGestoras()).extracting("codigo").containsExactly("UG-TEST");
    }

    @Test
    void rejectsRoleIdsThatAreMissingOrDisabled() {
        UUID requestedRoleId = UUID.randomUUID();
        when(userRepository.existsByUsername("new-user")).thenReturn(false);
        when(passwordEncoder.encode("senha-segura")).thenReturn("bcrypt-hash");
        when(roleRepository.findAllByIdInAndEnabledTrue(Set.of(requestedRoleId))).thenReturn(List.of());

        assertThatThrownBy(() -> service.create(new UsuarioCreateRequestDto(
                "new-user", "senha-segura", "Novo Usuário", true, Set.of(requestedRoleId), Set.of())))
                .isInstanceOf(RegraDeNegocioException.class);

        verify(userRepository, never()).save(any(AppUser.class));
    }

    @Test
    void rejectsDuplicateUsernameBeforeEncodingPassword() {
        when(userRepository.existsByUsername("existing")).thenReturn(true);

        assertThatThrownBy(() -> service.create(new UsuarioCreateRequestDto(
                " existing ", "senha-segura", "Nome", true, Set.of(), Set.of())))
                .isInstanceOf(RegraDeNegocioException.class);

        verify(passwordEncoder, never()).encode(any());
        verify(userRepository, never()).save(any(AppUser.class));
    }

    @Test
    void findAllEvaluatesOptionalFilters() {
        doAnswer(PredicateSpecificationTestSupport.emptyPageAfterEvaluatingSpecification())
                .when(userRepository).findBy(any(PredicateSpecification.class), any());

        assertThat(service.findAll(Pageable.unpaged(), " admin ", " Nome ", true)).isEmpty();
        assertThat(service.findAll(Pageable.unpaged(), " ", null, null)).isEmpty();
    }

    @Test
    void findByIdReturnsSafeUserFieldsAndRejectsMissingUser() {
        UUID id = UUID.randomUUID();
        AppUser user = new AppUser("admin", "secret-hash", "Administrator");
        user.setId(id);
        when(userRepository.findById(id)).thenReturn(Optional.of(user), Optional.empty());

        var response = service.findById(id);

        assertThat(response.id()).isEqualTo(id);
        assertThat(response.username()).isEqualTo("admin");
        assertThat(response.fullName()).isEqualTo("Administrator");
        assertThatThrownBy(() -> service.findById(id))
                .isInstanceOf(com.sysprotect.receitasmedicas.exception.RegistroNaoEncontradoException.class);
    }

    @Test
    void createDefaultsEnabledWhenUnsetAndRejectsUnavailableUnits() {
        when(userRepository.existsByUsername("new-user")).thenReturn(false);
        when(passwordEncoder.encode("senha-segura")).thenReturn("bcrypt-hash");
        when(roleRepository.findAllByIdInAndEnabledTrue(Set.of())).thenReturn(List.of());
        when(unidadeRepository.findAllByIdInAndAtivoTrue(Set.of())).thenReturn(List.of());
        when(userRepository.save(any(AppUser.class))).thenAnswer(invocation -> invocation.getArgument(0));

        var response = service.create(new UsuarioCreateRequestDto(
                "new-user", "senha-segura", "Novo Usuário", null, Set.of(), null));

        assertThat(response.enabled()).isTrue();
        assertThat(response.roles()).isEmpty();
        assertThat(response.unidadesGestoras()).isEmpty();

        UUID unavailableUnit = UUID.randomUUID();
        when(unidadeRepository.findAllByIdInAndAtivoTrue(Set.of(unavailableUnit))).thenReturn(List.of());
        assertThatThrownBy(() -> service.create(new UsuarioCreateRequestDto(
                "other-user", "senha-segura", "Outro Usuário", true, Set.of(), Set.of(unavailableUnit))))
                .isInstanceOf(RegraDeNegocioException.class);
    }

    @Test
    void updateWithoutPasswordKeepsExistingHashAndAppliesNewAccountState() {
        UUID id = UUID.randomUUID();
        UUID roleId = UUID.randomUUID();
        AppUser user = new AppUser("user", "old-hash", "Old Name");
        RoleModel role = new RoleModel("ROLE_ADMIN");
        role.setId(roleId);
        when(userRepository.findById(id)).thenReturn(Optional.of(user));
        when(roleRepository.findAllByIdInAndEnabledTrue(Set.of(roleId))).thenReturn(List.of(role));
        when(unidadeRepository.findAllByIdInAndAtivoTrue(Set.of())).thenReturn(List.of());
        when(userRepository.save(user)).thenReturn(user);

        var response = service.update(id, new UsuarioUpdateRequestDto(
                " New Name ", " ", false, Set.of(roleId), null));

        assertThat(user.getPassword()).isEqualTo("old-hash");
        assertThat(user.getFullName()).isEqualTo("New Name");
        assertThat(user.isEnabled()).isFalse();
        assertThat(response.roles()).extracting("name").containsExactly("ROLE_ADMIN");
        verify(passwordEncoder, never()).encode(any());
    }

    @Test
    void updateEncodesProvidedPasswordAndRejectsUnknownUser() {
        UUID id = UUID.randomUUID();
        AppUser user = new AppUser("user", "old-hash", "Name");
        when(userRepository.findById(id)).thenReturn(Optional.of(user), Optional.empty());
        when(passwordEncoder.encode("new-password")).thenReturn("new-hash");
        when(roleRepository.findAllByIdInAndEnabledTrue(Set.of())).thenReturn(List.of());
        when(unidadeRepository.findAllByIdInAndAtivoTrue(Set.of())).thenReturn(List.of());
        when(userRepository.save(user)).thenReturn(user);
        UsuarioUpdateRequestDto request = new UsuarioUpdateRequestDto(
                "Name", "new-password", true, Set.of(), Set.of());

        service.update(id, request);

        assertThat(user.getPassword()).isEqualTo("new-hash");
        assertThatThrownBy(() -> service.update(id, request))
                .isInstanceOf(com.sysprotect.receitasmedicas.exception.RegistroNaoEncontradoException.class);
    }
}
