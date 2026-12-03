package com.sysprotect.receitasmedicas.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.http.ResponseEntity;

import com.sysprotect.receitasmedicas.dto.request.LoginRequestDto;
import com.sysprotect.receitasmedicas.dto.request.RefreshTokenRequestDto;
import com.sysprotect.receitasmedicas.dto.response.AuthResponseDto;
import com.sysprotect.receitasmedicas.service.AuthService;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
@DisplayName("Testes do AuthController")
class AuthControllerTest {

    @Mock
    private AuthService authService;

    @InjectMocks
    private AuthController authController;

    @Test
    @DisplayName("login delega ao AuthService e retorna 200 com AuthResponseDto")
    void loginDelegaoAoAuthServiceERetorna200() {
        // Arrange
        LoginRequestDto request = new LoginRequestDto("usuario", "senha123");
        AuthResponseDto esperado = new AuthResponseDto(
                "access.token.valido",
                "refresh.token.valido",
                "Bearer",
                900000L
        );
        when(authService.login(request)).thenReturn(esperado);

        // Act
        ResponseEntity<AuthResponseDto> response = authController.login(request);

        // Assert
        assertThat(response).isNotNull();
        assertThat(response.getStatusCode().is2xxSuccessful()).isTrue();
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().accessToken()).isEqualTo("access.token.valido");
        assertThat(response.getBody().refreshToken()).isEqualTo("refresh.token.valido");
        assertThat(response.getBody().tokenType()).isEqualTo("Bearer");
        assertThat(response.getBody().expiresIn()).isEqualTo(900000L);

        verify(authService).login(request);
    }

    @Test
    @DisplayName("refresh delega ao AuthService e retorna 200 com AuthResponseDto")
    void refreshDelegaoAoAuthServiceERetorna200() {
        // Arrange
        RefreshTokenRequestDto request = new RefreshTokenRequestDto("refresh.token.valido");
        AuthResponseDto esperado = new AuthResponseDto(
                "novo.access.token",
                "novo.refresh.token",
                "Bearer",
                900000L
        );
        when(authService.refreshToken(request)).thenReturn(esperado);

        // Act
        ResponseEntity<AuthResponseDto> response = authController.refreshToken(request);

        // Assert
        assertThat(response).isNotNull();
        assertThat(response.getStatusCode().is2xxSuccessful()).isTrue();
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().accessToken()).isEqualTo("novo.access.token");
        assertThat(response.getBody().refreshToken()).isEqualTo("novo.refresh.token");

        verify(authService).refreshToken(request);
    }
}
