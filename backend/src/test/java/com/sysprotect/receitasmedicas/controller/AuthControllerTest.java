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
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import com.sysprotect.receitasmedicas.dto.request.LoginRequestDto;
import com.sysprotect.receitasmedicas.dto.request.MfaVerificationRequestDto;
import com.sysprotect.receitasmedicas.dto.request.RefreshTokenRequestDto;
import com.sysprotect.receitasmedicas.dto.response.AuthResponseDto;
import com.sysprotect.receitasmedicas.enums.AuthStage;
import com.sysprotect.receitasmedicas.service.AuthService;

@ExtendWith(MockitoExtension.class)
@DisplayName("Testes do AuthController")
class AuthControllerTest {

    @Mock
    private AuthService authService;

    @InjectMocks
    private AuthController authController;

    @Test
    @DisplayName("login retorna 200 e os tokens emitidos")
    void loginRetornaTokens() {
        // Arrange
        LoginRequestDto request = new LoginRequestDto("admin", "Admin@123");
        AuthResponseDto authResponse = new AuthResponseDto(
                AuthStage.MFA_SETUP_REQUIRED,
                "challenge-token",
                "totp-secret",
                "otpauth://totp/SysProtect%3Aadmin",
                null,
                null,
                null,
                null);
        when(authService.login(request)).thenReturn(authResponse);

        // Act
        ResponseEntity<AuthResponseDto> response = authController.login(request);

        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isEqualTo(authResponse);
        verify(authService).login(request);
    }

    @Test
    @DisplayName("refreshToken retorna 200 e os tokens renovados")
    void refreshTokenRetornaTokens() {
        // Arrange
        RefreshTokenRequestDto request = new RefreshTokenRequestDto("refresh-token");
        AuthResponseDto authResponse = new AuthResponseDto(
                AuthStage.AUTHENTICATED,
                null,
                null,
                null,
                "novo-access-token",
                "novo-refresh-token",
                "Bearer",
                900L);
        when(authService.refreshToken(request)).thenReturn(authResponse);

        // Act
        ResponseEntity<AuthResponseDto> response = authController.refreshToken(request);

        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isEqualTo(authResponse);
        verify(authService).refreshToken(request);
    }

    @Test
    @DisplayName("verifyMfa retorna 200 após validar o código")
    void verifyMfaRetornaTokens() {
        MfaVerificationRequestDto request = new MfaVerificationRequestDto("challenge", "123456");
        AuthResponseDto authResponse = new AuthResponseDto(
                AuthStage.AUTHENTICATED,
                null,
                null,
                null,
                "access-token",
                "refresh-token",
                "Bearer",
                900L);
        when(authService.verifyMfa(request)).thenReturn(authResponse);

        ResponseEntity<AuthResponseDto> response = authController.verifyMfa(request);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isEqualTo(authResponse);
        verify(authService).verifyMfa(request);
    }
}
