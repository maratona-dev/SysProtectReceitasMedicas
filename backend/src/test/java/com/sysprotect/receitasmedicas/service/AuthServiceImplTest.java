package com.sysprotect.receitasmedicas.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Set;
import java.util.UUID;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.sysprotect.receitasmedicas.config.JwtProperties;
import com.sysprotect.receitasmedicas.dto.request.LoginRequestDto;
import com.sysprotect.receitasmedicas.dto.response.LoginResponseDto;
import com.sysprotect.receitasmedicas.exception.RegistroNaoEncontradoException;
import com.sysprotect.receitasmedicas.model.AppUser;
import com.sysprotect.receitasmedicas.model.RoleModel;
import com.sysprotect.receitasmedicas.repository.AppUserRepository;
import com.sysprotect.receitasmedicas.security.JwtTokenProvider;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
@DisplayName("Testes do AuthServiceImpl")
class AuthServiceImplTest {

    @Mock
    private AppUserRepository appUserRepository;

    @Mock
    private JwtTokenProvider jwtTokenProvider;

    @Mock
    private JwtProperties jwtProperties;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private AuthServiceImpl authService;

    private AppUser usuarioAtivo() {
        RoleModel role = new RoleModel("ADMIN");
        role.setId(UUID.randomUUID());

        AppUser usuario = new AppUser("usuario", "senha-criptografada", "Usuario Teste");
        usuario.setId(UUID.randomUUID());
        usuario.setEnabled(true);
        usuario.setRoles(Set.of(role));
        return usuario;
    }

    private LoginRequestDto requestValida() {
        return new LoginRequestDto("usuario", "senha123");
    }

    @Test
    @DisplayName("login com credenciais validas retorna token de acesso")
    void loginComCredenciaisValidasRetornaToken() {
        // Arrange
        AppUser usuario = usuarioAtivo();
        when(appUserRepository.findByUsername("usuario")).thenReturn(java.util.Optional.of(usuario));
        when(passwordEncoder.matches("senha123", "senha-criptografada")).thenReturn(true);
        when(jwtTokenProvider.createToken("usuario", "ADMIN")).thenReturn("jwt.token.valido");
        when(jwtProperties.getExpirationMs()).thenReturn(900000L);

        // Act
        LoginResponseDto response = authService.login(requestValida());

        // Assert
        assertThat(response).isNotNull();
        assertThat(response.accessToken()).isEqualTo("jwt.token.valido");
        assertThat(response.tokenType()).isEqualTo("Bearer");
        assertThat(response.username()).isEqualTo("usuario");
        assertThat(response.role()).isEqualTo("ADMIN");
        assertThat(response.expiresIn()).isEqualTo(900000L);

        verify(appUserRepository).findByUsername("usuario");
        verify(passwordEncoder).matches("senha123", "senha-criptografada");
        verify(jwtTokenProvider).createToken("usuario", "ADMIN");
    }

    @Test
    @DisplayName("login com usuario nao encontrado lança RegistroNaoEncontradoException")
    void loginComUsuarioNaoEncontradoLancaExcecao() {
        // Arrange
        when(appUserRepository.findByUsername("inexistente")).thenReturn(java.util.Optional.empty());

        // Act & Assert
        assertThatThrownBy(() -> authService.login(new LoginRequestDto("inexistente", "senha123")))
                .isInstanceOf(RegistroNaoEncontradoException.class);

        verify(appUserRepository).findByUsername("inexistente");
        verify(passwordEncoder, never()).matches(any(), any());
        verify(jwtTokenProvider, never()).createToken(any(), any());
    }

    @Test
    @DisplayName("login com usuario desativado lança DisabledException")
    void loginComUsuarioDesativadoLancaExcecao() {
        // Arrange
        AppUser usuario = usuarioAtivo();
        usuario.setEnabled(false);
        when(appUserRepository.findByUsername("usuario")).thenReturn(java.util.Optional.of(usuario));
        when(passwordEncoder.matches("senha123", "senha-criptografada")).thenReturn(true);

        // Act & Assert
        assertThatThrownBy(() -> authService.login(requestValida()))
                .isInstanceOf(DisabledException.class);

        verify(appUserRepository).findByUsername("usuario");
        verify(passwordEncoder).matches("senha123", "senha-criptografada");
        verify(jwtTokenProvider, never()).createToken(any(), any());
    }

    @Test
    @DisplayName("login com senha invalida lança BadCredentialsException")
    void loginComSenhaInvalidaLancaExcecao() {
        // Arrange
        AppUser usuario = usuarioAtivo();
        when(appUserRepository.findByUsername("usuario")).thenReturn(java.util.Optional.of(usuario));
        when(passwordEncoder.matches("senha123", "senha-criptografada")).thenReturn(false);

        // Act & Assert
        assertThatThrownBy(() -> authService.login(requestValida()))
                .isInstanceOf(BadCredentialsException.class);

        verify(appUserRepository).findByUsername("usuario");
        verify(passwordEncoder).matches("senha123", "senha-criptografada");
        verify(jwtTokenProvider, never()).createToken(any(), any());
    }

    @Test
    @DisplayName("login quando usuario nao possui role habilitada default para USER")
    void loginSemRoleHabilitadaDefaultParaUser() {
        // Arrange
        AppUser usuario = new AppUser("usuario", "senha-criptografada", "Usuario Teste");
        usuario.setId(UUID.randomUUID());
        usuario.setEnabled(true);
        usuario.setRoles(Set.of());
        when(appUserRepository.findByUsername("usuario")).thenReturn(java.util.Optional.of(usuario));
        when(passwordEncoder.matches("senha123", "senha-criptografada")).thenReturn(true);
        when(jwtTokenProvider.createToken("usuario", "USER")).thenReturn("jwt.token.valido");
        when(jwtProperties.getExpirationMs()).thenReturn(900000L);

        // Act
        LoginResponseDto response = authService.login(requestValida());

        // Assert
        assertThat(response).isNotNull();
        assertThat(response.role()).isEqualTo("USER");
        assertThat(response.accessToken()).isEqualTo("jwt.token.valido");
    }
}
