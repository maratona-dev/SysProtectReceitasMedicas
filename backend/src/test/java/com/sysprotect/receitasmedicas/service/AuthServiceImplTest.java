package com.sysprotect.receitasmedicas.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;

import com.sysprotect.receitasmedicas.config.JwtProperties;
import com.sysprotect.receitasmedicas.dto.request.LoginRequestDto;
import com.sysprotect.receitasmedicas.dto.request.RefreshTokenRequestDto;
import com.sysprotect.receitasmedicas.dto.response.AuthResponseDto;
import com.sysprotect.receitasmedicas.security.JwtTokenProvider;

@ExtendWith(MockitoExtension.class)
@DisplayName("Testes do AuthService")
class AuthServiceImplTest {

    @Mock
    private AuthenticationManager authenticationManager;

    @Mock
    private CustomUserDetailsService userDetailsService;

    @Mock
    private JwtTokenProvider jwtTokenProvider;

    @Mock
    private JwtProperties jwtProperties;

    @InjectMocks
    private AuthServiceImpl authService;

    @Test
    @DisplayName("login autentica as credenciais e retorna access e refresh tokens")
    void loginRetornaTokens() {
        // Arrange
        LoginRequestDto request = new LoginRequestDto("admin", "Admin@123");
        Authentication authentication = UsernamePasswordAuthenticationToken.authenticated(
                "admin",
                null,
                List.of(new SimpleGrantedAuthority("ROLE_ADMIN"))
        );
        when(authenticationManager.authenticate(any(Authentication.class)))
                .thenReturn(authentication);
        when(jwtTokenProvider.createToken("admin", "ROLE_ADMIN")).thenReturn("access-token");
        when(jwtTokenProvider.createRefreshToken("admin")).thenReturn("refresh-token");
        when(jwtProperties.getExpirationMs()).thenReturn(900_000L);

        // Act
        AuthResponseDto response = authService.login(request);

        // Assert
        assertThat(response.accessToken()).isEqualTo("access-token");
        assertThat(response.refreshToken()).isEqualTo("refresh-token");
        assertThat(response.tokenType()).isEqualTo("Bearer");
        assertThat(response.expiresIn()).isEqualTo(900L);
        verify(authenticationManager).authenticate(any(Authentication.class));
    }

    @Test
    @DisplayName("login propaga falha quando as credenciais são inválidas")
    void loginComCredenciaisInvalidas() {
        // Arrange
        LoginRequestDto request = new LoginRequestDto("admin", "senha-incorreta");
        when(authenticationManager.authenticate(any(Authentication.class)))
                .thenThrow(new BadCredentialsException("Credenciais inválidas."));

        // Act & Assert
        assertThatThrownBy(() -> authService.login(request))
                .isInstanceOf(BadCredentialsException.class);
    }

    @Test
    @DisplayName("refreshToken valida o refresh token e emite um novo par de tokens")
    void refreshTokenRetornaTokens() {
        // Arrange
        RefreshTokenRequestDto request = new RefreshTokenRequestDto("refresh-token-valido");
        var user = User.withUsername("admin")
                .password("hash")
                .authorities("ROLE_ADMIN")
                .build();
        when(jwtTokenProvider.validateRefreshToken("refresh-token-valido")).thenReturn(true);
        when(jwtTokenProvider.getUsername("refresh-token-valido")).thenReturn("admin");
        when(userDetailsService.loadUserByUsername("admin")).thenReturn(user);
        when(jwtTokenProvider.createToken("admin", "ROLE_ADMIN")).thenReturn("novo-access-token");
        when(jwtTokenProvider.createRefreshToken("admin")).thenReturn("novo-refresh-token");
        when(jwtProperties.getExpirationMs()).thenReturn(900_000L);

        // Act
        AuthResponseDto response = authService.refreshToken(request);

        // Assert
        assertThat(response.accessToken()).isEqualTo("novo-access-token");
        assertThat(response.refreshToken()).isEqualTo("novo-refresh-token");
        assertThat(response.expiresIn()).isEqualTo(900L);
        verify(userDetailsService).loadUserByUsername("admin");
    }

    @Test
    @DisplayName("refreshToken rejeita token inválido sem consultar usuário")
    void refreshTokenInvalido() {
        // Arrange
        RefreshTokenRequestDto request = new RefreshTokenRequestDto("token-invalido");
        when(jwtTokenProvider.validateRefreshToken("token-invalido")).thenReturn(false);

        // Act & Assert
        assertThatThrownBy(() -> authService.refreshToken(request))
                .isInstanceOf(BadCredentialsException.class);
        verify(userDetailsService, never()).loadUserByUsername(any());
    }
}
