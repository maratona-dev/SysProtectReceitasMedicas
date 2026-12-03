package com.sysprotect.receitasmedicas.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import com.sysprotect.receitasmedicas.config.JwtProperties;
import com.sysprotect.receitasmedicas.dto.request.LoginRequestDTO;
import com.sysprotect.receitasmedicas.dto.response.LoginResponseDTO;
import com.sysprotect.receitasmedicas.dto.response.UserDTO;
import com.sysprotect.receitasmedicas.model.AppUser;
import com.sysprotect.receitasmedicas.model.RefreshToken;
import com.sysprotect.receitasmedicas.model.RoleModel;
import com.sysprotect.receitasmedicas.repository.AppUserRepository;
import com.sysprotect.receitasmedicas.repository.RefreshTokenRepository;
import com.sysprotect.receitasmedicas.security.JwtTokenProvider;

import jakarta.servlet.http.HttpServletRequest;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    private final AppUserRepository appUserRepository = mock(AppUserRepository.class);
    private final RefreshTokenRepository refreshTokenRepository = mock(RefreshTokenRepository.class);
    private final JwtTokenProvider jwtTokenProvider = mock(JwtTokenProvider.class);
    private final org.springframework.security.crypto.password.PasswordEncoder passwordEncoder =
        mock(org.springframework.security.crypto.password.PasswordEncoder.class);
    private final JwtProperties jwtProperties = mock(JwtProperties.class);

    private final AuthService authService = new AuthService(
        appUserRepository,
        refreshTokenRepository,
        jwtTokenProvider,
        passwordEncoder,
        jwtProperties
    );

    private AppUser usuarioAtivo() {
        RoleModel role = new RoleModel("ADMIN");
        role.setId(UUID.randomUUID());
        AppUser user = new AppUser("admin", "$2a$10$senha-criptografada", "Administrador");
        user.setId(UUID.randomUUID());
        user.setEnabled(true);
        user.setRoles(Set.of(role));
        return user;
    }

    private LoginRequestDTO request(String username, String password) {
        LoginRequestDTO dto = new LoginRequestDTO();
        dto.setUsername(username);
        dto.setPassword(password);
        return dto;
    }

    @Test
    @DisplayName("login com credenciais validas retorna access token e dados do usuario")
    void loginSucesso() {
        AppUser user = usuarioAtivo();
        when(appUserRepository.findByUsername("admin")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("123456", "$2a$10$senha-criptografada")).thenReturn(true);
        when(jwtTokenProvider.createToken("admin", List.of("ADMIN"))).thenReturn("access-token");
        when(jwtTokenProvider.createRefreshToken("admin")).thenReturn("refresh-token");
        when(jwtProperties.getExpirationMs()).thenReturn(900000L);

        LoginResponseDTO result = authService.login(request("admin", "123456"));

        assertThat(result.getAccessToken()).isEqualTo("access-token");
        assertThat(result.getTokenType()).isEqualTo("Bearer");
        assertThat(result.getExpiresIn()).isEqualTo(900);
        assertThat(result.getUser().getUsername()).isEqualTo("admin");
        assertThat(result.getUser().getRoles()).containsExactly("ADMIN");
        assertThat(result.getRefreshToken()).isEqualTo("refresh-token");

        verify(refreshTokenRepository).save(org.mockito.ArgumentMatchers.any(RefreshToken.class));
    }

    @Test
    @DisplayName("login com senha invalida lancar BadCredentialsException")
    void loginSenhaInvalida() {
        AppUser user = usuarioAtivo();
        when(appUserRepository.findByUsername("admin")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("senha-errada", "$2a$10$senha-criptografada")).thenReturn(false);

        assertThatThrownBy(() -> authService.login(request("admin", "senha-errada")))
            .isInstanceOf(BadCredentialsException.class)
            .hasMessage("Senha inválida");
    }

    @Test
    @DisplayName("login com usuario nao encontrado lancar UsernameNotFoundException")
    void loginUsuarioNaoEncontrado() {
        when(appUserRepository.findByUsername("inexistente")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> authService.login(request("inexistente", "123456")))
            .isInstanceOf(UsernameNotFoundException.class)
            .hasMessage("Usuário não encontrado");
    }

    @Test
    @DisplayName("login com usuario inativo lancar BadCredentialsException")
    void loginUsuarioInativo() {
        AppUser user = usuarioAtivo();
        user.setEnabled(false);
        when(appUserRepository.findByUsername("admin")).thenReturn(Optional.of(user));

        assertThatThrownBy(() -> authService.login(request("admin", "123456")))
            .isInstanceOf(BadCredentialsException.class)
            .hasMessage("Usuário inativo");
    }
}
