package com.sysprotect.receitasmedicas.service;

import java.time.Instant;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.sysprotect.receitasmedicas.config.JwtProperties;
import com.sysprotect.receitasmedicas.dto.request.LoginRequestDTO;
import com.sysprotect.receitasmedicas.dto.response.LoginResponseDTO;
import com.sysprotect.receitasmedicas.dto.response.UserDTO;
import com.sysprotect.receitasmedicas.model.AppUser;
import com.sysprotect.receitasmedicas.model.RefreshToken;
import com.sysprotect.receitasmedicas.repository.AppUserRepository;
import com.sysprotect.receitasmedicas.repository.RefreshTokenRepository;
import com.sysprotect.receitasmedicas.security.JwtTokenProvider;

@Service
@Transactional(readOnly = true)
public class AuthService {

    private final AppUserRepository appUserRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final JwtTokenProvider jwtTokenProvider;
    private final PasswordEncoder passwordEncoder;
    private final JwtProperties jwtProperties;

    public AuthService(
            AppUserRepository appUserRepository,
            RefreshTokenRepository refreshTokenRepository,
            JwtTokenProvider jwtTokenProvider,
            PasswordEncoder passwordEncoder,
            JwtProperties jwtProperties) {

        this.appUserRepository = appUserRepository;
        this.refreshTokenRepository = refreshTokenRepository;
        this.jwtTokenProvider = jwtTokenProvider;
        this.passwordEncoder = passwordEncoder;
        this.jwtProperties = jwtProperties;
    }

    /**
     * Autentica o usuário, gera access token e refresh token (persistido).
     * O refresh token deve ser enviado ao cliente via cookie HttpOnly pelo controller.
     */
    @Transactional
    public LoginResponseDTO login(LoginRequestDTO request) {

        AppUser user = appUserRepository.findByUsername(request.getUsername())
                .orElseThrow(() -> new UsernameNotFoundException("Usuário não encontrado"));

        if (!user.isEnabled()) {
            throw new BadCredentialsException("Usuário inativo");
        }

        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new BadCredentialsException("Senha inválida");
        }

        List<String> roles = user.getRoles().stream()
                .filter(role -> role.isEnabled())
                .map(role -> role.getName().replace("ROLE_", ""))
                .sorted()
                .collect(Collectors.toList());

        String accessToken = jwtTokenProvider.createToken(user.getUsername(), roles);
        String refreshToken = jwtTokenProvider.createRefreshToken(user.getUsername());

        Instant refreshExpiry = Instant.now()
                .plusMillis(jwtProperties.getRefreshExpirationMs());

        RefreshToken refreshTokenEntity = new RefreshToken(user, refreshToken, refreshExpiry);
        refreshTokenRepository.save(refreshTokenEntity);

        UserDTO userDTO = new UserDTO(
                user.getId(),
                user.getUsername(),
                user.getFullName(),
                roles);

        return new LoginResponseDTO(
                accessToken,
                jwtProperties.getExpirationMs() / 1000,
                userDTO,
                refreshToken);
    }

    /**
     * Renova o access token a partir de um refresh token válido.
     * Implementa rotação: o refresh token antigo é revogado e um novo é emitido.
     */
    @Transactional
    public LoginResponseDTO refresh(String refreshToken) {

        RefreshToken refreshTokenEntity = refreshTokenRepository.findByToken(refreshToken)
                .orElseThrow(() -> new BadCredentialsException("Refresh token inválido"));

        if (!refreshTokenEntity.isValid()) {
            refreshTokenRepository.deleteById(refreshTokenEntity.getId());
            throw new BadCredentialsException("Refresh token expirado ou revogado");
        }

        AppUser user = refreshTokenEntity.getUser();

        if (!user.isEnabled()) {
            throw new BadCredentialsException("Usuário inativo");
        }

        // Rotação de refresh token: revoga o antigo e emite um novo.
        refreshTokenEntity.setRevoked(true);

        String newRefreshToken = jwtTokenProvider.createRefreshToken(user.getUsername());
        Instant refreshExpiry = Instant.now()
                .plusMillis(jwtProperties.getRefreshExpirationMs());
        RefreshToken newRefreshTokenEntity = new RefreshToken(user, newRefreshToken, refreshExpiry);
        refreshTokenRepository.save(newRefreshTokenEntity);

        List<String> roles = user.getRoles().stream()
                .filter(role -> role.isEnabled())
                .map(role -> role.getName().replace("ROLE_", ""))
                .sorted()
                .collect(Collectors.toList());

        String accessToken = jwtTokenProvider.createToken(user.getUsername(), roles);

        UserDTO userDTO = new UserDTO(
                user.getId(),
                user.getUsername(),
                user.getFullName(),
                roles);

        return new LoginResponseDTO(
                accessToken,
                jwtProperties.getExpirationMs() / 1000,
                userDTO,
                newRefreshToken);
    }

    /**
     * Revoga o refresh token informado (logout).
     */
    @Transactional
    public void logout(String refreshToken) {

        refreshTokenRepository.findByToken(refreshToken).ifPresent(rt -> {
            rt.setRevoked(true);
            refreshTokenRepository.save(rt);
        });
    }

    /**
     * Retorna os dados do usuário autenticado a partir do username.
     * Nunca confia em dados enviados pelo cliente para identificar a sessão.
     */
    public UserDTO getCurrentUser(String username) {

        AppUser user = appUserRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("Usuário não encontrado"));

        if (!user.isEnabled()) {
            throw new BadCredentialsException("Usuário inativo");
        }

        List<String> roles = user.getRoles().stream()
                .filter(role -> role.isEnabled())
                .map(role -> role.getName().replace("ROLE_", ""))
                .sorted()
                .collect(Collectors.toList());

        return new UserDTO(
                user.getId(),
                user.getUsername(),
                user.getFullName(),
                roles);
    }

    /**
     * Revoga todos os refresh tokens de um usuário (ex.: em caso de suspeita de
     * comprometimento de credenciais).
     */
    @Transactional
    public void revokeAllUserTokens(AppUser user) {
        refreshTokenRepository.deleteByUser(user);
    }

    public UUID getUserId(String username) {
        return appUserRepository.findByUsername(username)
                .map(AppUser::getId)
                .orElse(null);
    }
}
