package com.sysprotect.receitasmedicas.service;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.PredicateSpecification;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.sysprotect.receitasmedicas.dto.request.UsuarioCreateRequestDto;
import com.sysprotect.receitasmedicas.dto.request.UsuarioUpdateRequestDto;
import com.sysprotect.receitasmedicas.dto.response.AppUserResponseDto;
import com.sysprotect.receitasmedicas.dto.response.RoleResponseDto;
import com.sysprotect.receitasmedicas.dto.response.UnidadeGestoraResponseDto;
import com.sysprotect.receitasmedicas.exception.RegistroNaoEncontradoException;
import com.sysprotect.receitasmedicas.exception.RegraDeNegocioException;
import com.sysprotect.receitasmedicas.model.AppUser;
import com.sysprotect.receitasmedicas.model.RoleModel;
import com.sysprotect.receitasmedicas.model.UnidadeGestora;
import com.sysprotect.receitasmedicas.repository.AppUserRepository;
import com.sysprotect.receitasmedicas.repository.RoleRepository;
import com.sysprotect.receitasmedicas.repository.UnidadeGestoraRepository;

@Service
@Transactional
public class UsuarioServiceImpl implements UsuarioService {

    private final AppUserRepository userRepository;
    private final RoleRepository roleRepository;
    private final UnidadeGestoraRepository unidadeRepository;
    private final PasswordEncoder passwordEncoder;

    public UsuarioServiceImpl(
            AppUserRepository userRepository,
            RoleRepository roleRepository,
            UnidadeGestoraRepository unidadeRepository,
            PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.unidadeRepository = unidadeRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional(readOnly = true)
    public Page<AppUserResponseDto> findAll(
            Pageable pageable, String username, String fullName, Boolean enabled) {
        PredicateSpecification<AppUser> filtros = PredicateSpecification.unrestricted();
        if (username != null && !username.isBlank()) {
            String filtro = "%" + username.trim().toLowerCase() + "%";
            filtros = filtros.and((from, builder) ->
                    builder.like(builder.lower(from.get("username")), filtro));
        }
        if (fullName != null && !fullName.isBlank()) {
            String filtro = "%" + fullName.trim().toLowerCase() + "%";
            filtros = filtros.and((from, builder) ->
                    builder.like(builder.lower(from.get("fullName")), filtro));
        }
        if (enabled != null) {
            filtros = filtros.and((from, builder) -> builder.equal(from.get("enabled"), enabled));
        }
        return userRepository.findBy(filtros, query -> query.page(pageable)).map(this::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public AppUserResponseDto findById(UUID id) {
        return toResponse(findUser(id));
    }

    @Override
    public AppUserResponseDto create(UsuarioCreateRequestDto request) {
        if (userRepository.existsByUsername(request.username().trim())) {
            throw new RegraDeNegocioException("usuario.username.duplicado", request.username());
        }
        AppUser user = new AppUser(
                request.username().trim(),
                passwordEncoder.encode(request.password()),
                request.fullName().trim());
        user.setEnabled(request.enabled() == null || request.enabled());
        user.setRoles(loadRoles(request.roleIds()));
        user.setUnidadesGestoras(loadUnidades(request.unidadesGestorasIds()));
        return toResponse(userRepository.save(user));
    }

    @Override
    public AppUserResponseDto update(UUID id, UsuarioUpdateRequestDto request) {
        AppUser user = findUser(id);
        user.setFullName(request.fullName().trim());
        user.setEnabled(request.enabled());
        if (request.password() != null && !request.password().isBlank()) {
            user.setPassword(passwordEncoder.encode(request.password()));
        }
        user.setRoles(loadRoles(request.roleIds()));
        user.setUnidadesGestoras(loadUnidades(request.unidadesGestorasIds()));
        return toResponse(userRepository.save(user));
    }

    private Set<RoleModel> loadRoles(Set<UUID> ids) {
        Set<UUID> requestedIds = ids == null ? Set.of() : ids;
        Set<RoleModel> roles = new HashSet<>(roleRepository.findAllByIdInAndEnabledTrue(requestedIds));
        if (roles.size() != requestedIds.size()) {
            throw new RegraDeNegocioException("usuario.roles.invalidas");
        }
        return roles;
    }

    private Set<UnidadeGestora> loadUnidades(Set<UUID> ids) {
        Set<UUID> requestedIds = ids == null ? Set.of() : ids;
        Set<UnidadeGestora> unidades = new HashSet<>(
                unidadeRepository.findAllByIdInAndAtivoTrue(requestedIds));
        if (unidades.size() != requestedIds.size()) {
            throw new RegraDeNegocioException("usuario.unidades.invalidas");
        }
        return unidades;
    }

    private AppUser findUser(UUID id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new RegistroNaoEncontradoException("usuario.notfound", id));
    }

    private AppUserResponseDto toResponse(AppUser user) {
        Set<RoleResponseDto> roles = user.getRoles().stream()
                .map(role -> new RoleResponseDto(role.getId(), role.getName(), role.isEnabled()))
                .collect(Collectors.toSet());
        Set<UnidadeGestoraResponseDto> unidades = user.getUnidadesGestoras().stream()
                .map(unidade -> new UnidadeGestoraResponseDto(
                        unidade.getId(),
                        unidade.getCodigo(),
                        unidade.getNome(),
                        unidade.getDescricao(),
                        unidade.getAtivo()))
                .collect(Collectors.toSet());
        return new AppUserResponseDto(
                user.getId(),
                user.getUsername(),
                user.getFullName(),
                user.isEnabled(),
                roles,
                unidades);
    }
}
