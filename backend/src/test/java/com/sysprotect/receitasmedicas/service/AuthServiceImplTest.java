package com.sysprotect.receitasmedicas.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Collection;
import java.util.Set;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;

import com.sysprotect.receitasmedicas.config.JwtProperties;
import com.sysprotect.receitasmedicas.dto.request.LoginRequestDto;
import com.sysprotect.receitasmedicas.dto.request.RefreshTokenRequestDto;
import com.sysprotect.receitasmedicas.dto.response.AuthResponseDto;
import com.sysprotect.receitasmedicas.security.JwtTokenProvider;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
@DisplayName("Testes do AuthServiceImpl")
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
    @DisplayName("login com credenciais validas retorna access e refresh tokens")
    void loginComCredenciaisValidasRetornaTokens() {
        // Arrange
        LoginRequestDto request = new LoginRequestDto("usuario", "senha123");
        Authentication authentication = mockAuthenticated("usuario", Set.of("ROLE_ADMIN"));
        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenReturn(authentication);
        when(jwtTokenProvider.createToken("usuario", "ROLE_ADMIN")).thenReturn("access.token");
        when(jwtTokenProvider.createRefreshToken("usuario")).thenReturn("refresh.token");
        when(jwtProperties.getExpirationMs()).thenReturn(900000L);

        // Act
        AuthResponseDto response = authService.login(request);

        // Assert
        assertThat(response).isNotNull();
        assertThat(response.accessToken()).isEqualTo("access.token");
        assertThat(response.refreshToken()).isEqualTo("refresh.token");
        assertThat(response.tokenType()).isEqualTo("Bearer");
        assertThat(response.expiresIn()).isEqualTo(900L);

        verify(authenticationManager).authenticate(any(UsernamePasswordAuthenticationToken.class));
        verify(jwtTokenProvider).createToken("usuario", "ROLE_ADMIN");
        verify(jwtTokenProvider).createRefreshToken("usuario");
    }

    @Test
    @DisplayName("login com credenciais invalidas lança BadCredentialsException")
    void loginComCredenciaisInvalidasLancaExcecao() {
        // Arrange
        LoginRequestDto request = new LoginRequestDto("usuario", "senhaErrada");
        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenThrow(new BadCredentialsException("Senha inválida"));

        // Act & Assert
        assertThatThrownBy(() -> authService.login(request))
                .isInstanceOf(BadCredentialsException.class);
    }

    @Test
    @DisplayName("refresh token valido retorna novos tokens")
    void refreshTokenValidoRetornaNovosTokens() {
        // Arrange
        RefreshTokenRequestDto request = new RefreshTokenRequestDto("refresh.token.valido");
        when(jwtTokenProvider.validateRefreshToken("refresh.token.valido")).thenReturn(true);
        when(jwtTokenProvider.getUsername("refresh.token.valido")).thenReturn("usuario");
        UserDetails usuarioAtivo = new User("usuario", "senha", true, true, true, true,
                java.util.List.of((GrantedAuthority) () -> "ROLE_USER"));
        when(userDetailsService.loadUserByUsername("usuario")).thenReturn(usuarioAtivo);
        when(jwtTokenProvider.createToken("usuario", "ROLE_USER")).thenReturn("novo.access");
        when(jwtTokenProvider.createRefreshToken("usuario")).thenReturn("novo.refresh");
        when(jwtProperties.getExpirationMs()).thenReturn(900000L);

        // Act
        AuthResponseDto response = authService.refreshToken(request);

        // Assert
        assertThat(response).isNotNull();
        assertThat(response.accessToken()).isEqualTo("novo.access");
        assertThat(response.refreshToken()).isEqualTo("novo.refresh");
        assertThat(response.expiresIn()).isEqualTo(900L);
    }

    @Test
    @DisplayName("refresh token invalido lança BadCredentialsException")
    void refreshTokenInvalidoLancaExcecao() {
        // Arrange
        RefreshTokenRequestDto request = new RefreshTokenRequestDto("refresh.token.invalido");
        when(jwtTokenProvider.validateRefreshToken("refresh.token.invalido")).thenReturn(false);

        // Act & Assert
        assertThatThrownBy(() -> authService.refreshToken(request))
                .isInstanceOf(BadCredentialsException.class);

        verify(userDetailsService, never()).loadUserByUsername(any());
        verify(jwtTokenProvider, never()).createToken(any(), any());
    }

    @Test
    @DisplayName("usuario desativado no refresh lança DisabledException")
    void refreshUsuarioDesativadoLancaExcecao() {
        // Arrange
        RefreshTokenRequestDto request = new RefreshTokenRequestDto("refresh.token.valido");
        when(jwtTokenProvider.validateRefreshToken("refresh.token.valido")).thenReturn(true);
        when(jwtTokenProvider.getUsername("refresh.token.valido")).thenReturn("usuario");
        UserDetails usuarioDesativado = new User("usuario", "senha", false, true, true, true,
                java.util.List.of((GrantedAuthority) () -> "ROLE_USER"));
        when(userDetailsService.loadUserByUsername("usuario")).thenReturn(usuarioDesativado);

        // Act & Assert
        assertThatThrownBy(() -> authService.refreshToken(request))
                .isInstanceOf(DisabledException.class);
    }

    private Authentication mockAuthenticated(String username, Set<String> roles) {
        Collection<GrantedAuthority> authorities = roles.stream()
                .map(role -> (GrantedAuthority) () -> role)
                .toList();
        return new UsernamePasswordAuthenticationToken(
                new User(username, "senha", true, true, true, true, authorities),
                null,
                authorities
        );
    }
}
