package com.sysprotect.receitasmedicas.controller;

import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.CookieValue;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.servlet.http.HttpServletRequest;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

import com.sysprotect.receitasmedicas.config.JwtProperties;
import com.sysprotect.receitasmedicas.dto.request.LoginRequestDTO;
import com.sysprotect.receitasmedicas.dto.response.LoginResponseDTO;
import com.sysprotect.receitasmedicas.dto.response.UserDTO;
import com.sysprotect.receitasmedicas.service.AuthService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletResponse;

@Tag(name = "Autenticação", description = "Endpoints de login, refresh de token e logout")
@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

    public static final String REFRESH_COOKIE_NAME = "REFRESH_TOKEN";

    private final AuthService authService;
    private final JwtProperties jwtProperties;

    public AuthController(AuthService authService, JwtProperties jwtProperties) {
        this.authService = authService;
        this.jwtProperties = jwtProperties;
    }

    @Operation(
        summary = "Autentica usuário e emite access e refresh tokens",
        description = """
        Realiza o login do usuário validando credenciais contra o banco de dados.
        O access token é retornado no corpo da resposta e deve ser enviado nas
        requisições subsequentes no cabeçalho `Authorization: Bearer <token>`.
        O refresh token é enviado em um cookie HttpOnly (`REFRESH_TOKEN`) e não
        é acessível via JavaScript.
        """
    )
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Autenticado com sucesso",
            content = @Content(schema = @Schema(implementation = LoginResponseDTO.class),
                examples = @ExampleObject(name = "Login sucesso", value = """
                {
                  "accessToken": "eyJhbG...",
                  "tokenType": "Bearer",
                  "expiresIn": 900,
                  "user": {
                    "id": "550e8400-e29b-41d4-a716-446655440000",
                    "username": "admin",
                    "name": "Administrador",
                    "roles": ["ADMIN", "USER"]
                  }
                }"""))),
        @ApiResponse(responseCode = "401", description = "Credenciais inválidas ou usuário inativo",
            content = @Content(schema = @Schema(implementation = String.class)))
    })
    @PostMapping("/login")
    public ResponseEntity<LoginResponseDTO> login(
            HttpServletResponse response,
            HttpServletRequest servletRequest) {

        // Lê o corpo bruto da requisição via InputStream para evitar corrupção
        // do JSON que ocorria com BufferedReader.readLine() + append sem separador.
        StringBuilder sb = new StringBuilder();
        try (InputStream inputStream = servletRequest.getInputStream()) {
            byte[] buffer = new byte[8192];
            int bytesRead;
            while ((bytesRead = inputStream.read(buffer)) != -1) {
                sb.append(new String(buffer, 0, bytesRead, StandardCharsets.UTF_8));
            }
        } catch (IOException e) {
            throw new RuntimeException("Erro ao ler corpo da requisição: " + e.getMessage(), e);
        }
        String rawBody = sb.toString();

        // Parse manual com Jackson
        com.fasterxml.jackson.databind.ObjectMapper objectMapper = new com.fasterxml.jackson.databind.ObjectMapper();
        LoginRequestDTO request;
        try {
            request = objectMapper.readValue(rawBody, LoginRequestDTO.class);
        } catch (Exception e) {
            throw new RuntimeException("Erro ao processar JSON do corpo: [" + rawBody + "] - " + e.getMessage(), e);
        }

        LoginResponseDTO result = authService.login(request);

        // O access token via corpo (JSON); o refresh token via cookie HttpOnly.
        // O campo refreshToken do LoginResponseDTO é anotado com @JsonIgnore,
        // portanto não é serializado na resposta, mas está disponível aqui.
        ResponseCookie cookie = ResponseCookie.from(REFRESH_COOKIE_NAME, result.getRefreshToken())
                .httpOnly(true)
                .secure(jwtProperties.isCookieSecure())
                .sameSite("Lax")
                .path("/api/v1/auth")
                .maxAge(jwtProperties.getRefreshExpirationMs() / 1000)
                .build();

        response.addHeader("Set-Cookie", cookie.toString());

        return ResponseEntity.ok(result);
    }

    @Operation(
        summary = "Renova o access token usando o refresh token",
        description = """
        Valida o refresh token armazenado no cookie HttpOnly e emite um novo
        access token. Implementa rotação de refresh token: o token antigo é
        revogado e um novo é emitido via cookie.
        """
    )
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Token renovado",
            content = @Content(schema = @Schema(implementation = LoginResponseDTO.class))),
        @ApiResponse(responseCode = "401", description = "Refresh token inválido ou expirado",
            content = @Content(schema = @Schema(implementation = String.class)))
    })
    @PostMapping("/refresh")
    public ResponseEntity<LoginResponseDTO> refresh(
            @Parameter(hidden = true) @CookieValue(value = REFRESH_COOKIE_NAME, required = false) String refreshToken,
            HttpServletResponse response) {

        if (refreshToken == null || refreshToken.isBlank()) {
            return ResponseEntity.status(401).build();
        }

        LoginResponseDTO result = authService.refresh(refreshToken);

        ResponseCookie cookie = ResponseCookie.from(REFRESH_COOKIE_NAME, result.getRefreshToken())
                .httpOnly(true)
                .secure(jwtProperties.isCookieSecure())
                .sameSite("Lax")
                .path("/api/v1/auth")
                .maxAge(jwtProperties.getRefreshExpirationMs() / 1000)
                .build();

        response.addHeader("Set-Cookie", cookie.toString());

        return ResponseEntity.ok(result);
    }

    @Operation(
        summary = "Encerra a sessão (logout)",
        description = """
        Revoga o refresh token do cookie HttpOnly e limpa o cookie do cliente.
        """
    )
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Sessão encerrada",
            content = @Content(schema = @Schema(implementation = String.class))),
        @ApiResponse(responseCode = "401", description = "Não autenticado",
            content = @Content(schema = @Schema(implementation = String.class)))
    })
    @PostMapping("/logout")
    public ResponseEntity<Void> logout(
            @Parameter(hidden = true) @CookieValue(value = REFRESH_COOKIE_NAME, required = false) String refreshToken,
            HttpServletResponse response) {

        if (refreshToken != null && !refreshToken.isBlank()) {
            authService.logout(refreshToken);
        }

        // Limpa o cookie no cliente.
        ResponseCookie cookie = ResponseCookie.from(REFRESH_COOKIE_NAME, "")
                .httpOnly(true)
                .secure(jwtProperties.isCookieSecure())
                .sameSite("Lax")
                .path("/api/v1/auth")
                .maxAge(0)
                .build();

        response.addHeader("Set-Cookie", cookie.toString());

        return ResponseEntity.ok().build();
    }

    @Operation(
        summary = "Retorna os dados do usuário autenticado",
        description = """
        Exige autenticação válida (access token). Retorna os dados do usuário
        associado ao token, incluindo seus perfis. Nunca confia em informações
        de usuário enviadas pelo frontend para identificar a sessão.
        """
    )
    @SecurityRequirement(name = "bearerAuth")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Dados do usuário",
            content = @Content(schema = @Schema(implementation = UserDTO.class))),
        @ApiResponse(responseCode = "401", description = "Não autenticado",
            content = @Content(schema = @Schema(implementation = String.class)))
    })
    @GetMapping("/me")
    public ResponseEntity<UserDTO> me(@AuthenticationPrincipal UserDetails userDetails) {

        UserDTO user = authService.getCurrentUser(userDetails.getUsername());

        return ResponseEntity.ok(user);
    }
}
