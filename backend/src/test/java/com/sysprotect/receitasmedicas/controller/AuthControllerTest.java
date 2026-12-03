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
import com.sysprotect.receitasmedicas.dto.response.LoginResponseDto;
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
    @DisplayName("login delega ao AuthService e retorna 200 com o token")
    void loginDelegaoAoAuthServiceERetorna200ComToken() {
        // Arrange
        LoginRequestDto request = new LoginRequestDto("usuario", "senha123");
        LoginResponseDto esperado = new LoginResponseDto(
                "jwt.token.valido",
                "Bearer",
                900000L,
                "usuario",
                "ADMIN"
        );
        when(authService.login(request)).thenReturn(esperado);

        // Act
        ResponseEntity<LoginResponseDto> response = authController.login(request);

        // Assert
        assertThat(response).isNotNull();
        assertThat(response.getStatusCode().is2xxSuccessful()).isTrue();
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().accessToken()).isEqualTo("jwt.token.valido");
        assertThat(response.getBody().tokenType()).isEqualTo("Bearer");
        assertThat(response.getBody().username()).isEqualTo("usuario");
        assertThat(response.getBody().role()).isEqualTo("ADMIN");
        assertThat(response.getBody().expiresIn()).isEqualTo(900000L);

        verify(authService).login(request);
    }
}
