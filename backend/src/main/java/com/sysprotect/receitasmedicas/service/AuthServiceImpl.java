package com.sysprotect.receitasmedicas.service;

import java.time.Duration;
import java.util.Collection;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.sysprotect.receitasmedicas.config.JwtProperties;
import com.sysprotect.receitasmedicas.dto.request.LoginRequestDto;
import com.sysprotect.receitasmedicas.dto.request.RefreshTokenRequestDto;
import com.sysprotect.receitasmedicas.dto.response.AuthResponseDto;
import com.sysprotect.receitasmedicas.security.JwtTokenProvider;

@Service
@Transactional(readOnly = true)
public class AuthServiceImpl implements AuthService {

    private static final String TOKEN_TYPE_BEARER = "Bearer";
    private static final String DEFAULT_ROLE = "ROLE_USER";

    private final AuthenticationManager authenticationManager;
    private final CustomUserDetailsService userDetailsService;
    private final JwtTokenProvider jwtTokenProvider;
    private final JwtProperties jwtProperties;

    public AuthServiceImpl(
            AuthenticationManager authenticationManager,
            CustomUserDetailsService userDetailsService,
            JwtTokenProvider jwtTokenProvider,
            JwtProperties jwtProperties) {
        this.authenticationManager = authenticationManager;
        this.userDetailsService = userDetailsService;
        this.jwtTokenProvider = jwtTokenProvider;
        this.jwtProperties = jwtProperties;
    }

    @Override
    public AuthResponseDto login(LoginRequestDto request) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.username(),
                        request.password()
                )
        );

        return emitirTokens(authentication.getName(), authentication.getAuthorities());
    }

    @Override
    public AuthResponseDto refreshToken(RefreshTokenRequestDto request) {
        if (!jwtTokenProvider.validateRefreshToken(request.refreshToken())) {
            throw new BadCredentialsException("Refresh token inválido ou expirado.");
        }

        String username = jwtTokenProvider.getUsername(request.refreshToken());
        UserDetails userDetails = userDetailsService.loadUserByUsername(username);

        if (!userDetails.isEnabled()) {
            throw new DisabledException("Usuário desabilitado.");
        }

        return emitirTokens(userDetails.getUsername(), userDetails.getAuthorities());
    }

    private AuthResponseDto emitirTokens(
            String username,
            Collection<? extends GrantedAuthority> authorities) {
        String role = authorities.stream()
                .map(GrantedAuthority::getAuthority)
                .filter(authority -> authority.startsWith("ROLE_"))
                .sorted()
                .findFirst()
                .orElse(DEFAULT_ROLE);

        String accessToken = jwtTokenProvider.createToken(username, role);
        String refreshToken = jwtTokenProvider.createRefreshToken(username);
        long expiresInSeconds = Duration.ofMillis(jwtProperties.getExpirationMs()).toSeconds();

        return new AuthResponseDto(
                accessToken,
                refreshToken,
                TOKEN_TYPE_BEARER,
                expiresInSeconds
        );
    }
}
