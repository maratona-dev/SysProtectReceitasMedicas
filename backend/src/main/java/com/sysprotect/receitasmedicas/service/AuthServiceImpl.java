package com.sysprotect.receitasmedicas.service;

import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.sysprotect.receitasmedicas.config.JwtProperties;
import com.sysprotect.receitasmedicas.dto.request.LoginRequestDto;
import com.sysprotect.receitasmedicas.dto.response.LoginResponseDto;
import com.sysprotect.receitasmedicas.exception.RegistroNaoEncontradoException;
import com.sysprotect.receitasmedicas.model.AppUser;
import com.sysprotect.receitasmedicas.model.RoleModel;
import com.sysprotect.receitasmedicas.repository.AppUserRepository;
import com.sysprotect.receitasmedicas.security.JwtTokenProvider;

@Service
@Transactional(readOnly = true)
public class AuthServiceImpl implements AuthService {

    private final AppUserRepository appUserRepository;
    private final JwtTokenProvider jwtTokenProvider;
    private final JwtProperties jwtProperties;
    private final PasswordEncoder passwordEncoder;

    public AuthServiceImpl(
            AppUserRepository appUserRepository,
            JwtTokenProvider jwtTokenProvider,
            JwtProperties jwtProperties,
            PasswordEncoder passwordEncoder) {

        this.appUserRepository = appUserRepository;
        this.jwtTokenProvider = jwtTokenProvider;
        this.jwtProperties = jwtProperties;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public LoginResponseDto login(LoginRequestDto request) {

        AppUser user = appUserRepository
                .findByUsername(request.username())
                .orElseThrow(() ->
                        new RegistroNaoEncontradoException("usuario.nao.encontrado", request.username()));

        if (!user.isEnabled()) {
            throw new DisabledException("Usuário desativado");
        }

        boolean senhaValida = passwordEncoder.matches(request.password(), user.getPassword());
        if (!senhaValida) {
            throw new BadCredentialsException("Senha inválida");
        }

        String role = user.getRoles().stream()
                .filter(RoleModel::isEnabled)
                .findFirst()
                .map(RoleModel::getName)
                .orElse("USER");

        String accessToken = jwtTokenProvider.createToken(user.getUsername(), role);

        return new LoginResponseDto(
                accessToken,
                "Bearer",
                jwtProperties.getExpirationMs(),
                user.getUsername(),
                role
        );
    }

}
