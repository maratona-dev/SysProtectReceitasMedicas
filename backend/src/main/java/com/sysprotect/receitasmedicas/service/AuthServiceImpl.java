package com.sysprotect.receitasmedicas.service;

import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.sysprotect.receitasmedicas.config.JwtProperties;
import com.sysprotect.receitasmedicas.dto.request.LoginRequestDto;
import com.sysprotect.receitasmedicas.dto.request.RefreshTokenRequestDto;
import com.sysprotect.receitasmedicas.dto.response.AuthResponseDto;
import com.sysprotect.receitasmedicas.dto.response.UnidadeGestoraResponseDto;
import com.sysprotect.receitasmedicas.exception.RegistroNaoEncontradoException;
import com.sysprotect.receitasmedicas.exception.RegraDeNegocioException;
import com.sysprotect.receitasmedicas.mapper.AppUserMapper;
import com.sysprotect.receitasmedicas.mapper.UnidadeGestoraMapper;
import com.sysprotect.receitasmedicas.model.AppUser;
import com.sysprotect.receitasmedicas.model.RoleModel;
import com.sysprotect.receitasmedicas.repository.AppUserRepository;
import com.sysprotect.receitasmedicas.security.JwtTokenProvider;

@Service
@Transactional(readOnly = true)
public class AuthServiceImpl implements AuthService {

    private final AuthenticationManager authenticationManager;
    private final AppUserRepository appUserRepository;
    private final JwtTokenProvider jwtTokenProvider;
    private final JwtProperties jwtProperties;
    private final AppUserMapper appUserMapper;
    private final UnidadeGestoraMapper unidadeGestoraMapper;

    public AuthServiceImpl(
            AuthenticationManager authenticationManager,
            AppUserRepository appUserRepository,
            JwtTokenProvider jwtTokenProvider,
            JwtProperties jwtProperties,
            AppUserMapper appUserMapper,
            UnidadeGestoraMapper unidadeGestoraMapper) {
        this.authenticationManager = authenticationManager;
        this.appUserRepository = appUserRepository;
        this.jwtTokenProvider = jwtTokenProvider;
        this.jwtProperties = jwtProperties;
        this.appUserMapper = appUserMapper;
        this.unidadeGestoraMapper = unidadeGestoraMapper;
    }

    @Override
    public AuthResponseDto login(LoginRequestDto dto) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(dto.username(), dto.password())
        );

        AppUser user = appUserRepository.findComDetalhesByUsername(dto.username())
                .orElseThrow(() -> new RegistroNaoEncontradoException("usuario.notfound", dto.username()));

        return gerarRespostaAutenticacao(user);
    }

    @Override
    public AuthResponseDto refresh(RefreshTokenRequestDto dto) {
        if (!jwtTokenProvider.isRefreshToken(dto.refreshToken())) {
            throw new RegraDeNegocioException("auth.token.invalido");
        }

        String username = jwtTokenProvider.getUsername(dto.refreshToken());
        AppUser user = appUserRepository.findComDetalhesByUsername(username)
                .orElseThrow(() -> new RegistroNaoEncontradoException("usuario.notfound", username));

        if (!user.isEnabled()) {
            throw new RegraDeNegocioException("auth.usuario.desabilitado");
        }

        return gerarRespostaAutenticacao(user);
    }

    private AuthResponseDto gerarRespostaAutenticacao(AppUser user) {
        Set<String> roles = user.getRoles().stream()
                .filter(RoleModel::isEnabled)
                .map(RoleModel::getName)
                .collect(Collectors.toSet());

        Set<UnidadeGestoraResponseDto> unidades = user.getUnidadesGestoras().stream()
                .filter(ug -> Boolean.TRUE.equals(ug.getAtivo()))
                .map(unidadeGestoraMapper::toResponse)
                .collect(Collectors.toSet());

        String accessToken = jwtTokenProvider.createToken(user.getUsername(), roles);
        String refreshToken = jwtTokenProvider.createRefreshToken(user.getUsername());

        return new AuthResponseDto(
                accessToken,
                refreshToken,
                "Bearer",
                jwtProperties.getExpirationMs(),
                appUserMapper.toResumo(user),
                roles,
                unidades
        );
    }
}
