package com.sysprotect.receitasmedicas.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.OptionalLong;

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
import com.sysprotect.receitasmedicas.dto.request.MfaVerificationRequestDto;
import com.sysprotect.receitasmedicas.dto.request.RefreshTokenRequestDto;
import com.sysprotect.receitasmedicas.dto.response.AuthResponseDto;
import com.sysprotect.receitasmedicas.enums.AuthStage;
import com.sysprotect.receitasmedicas.enums.MfaChallengeType;
import com.sysprotect.receitasmedicas.model.AppUser;
import com.sysprotect.receitasmedicas.model.MfaChallenge;
import com.sysprotect.receitasmedicas.model.RoleModel;
import com.sysprotect.receitasmedicas.repository.AppUserRepository;
import com.sysprotect.receitasmedicas.repository.MfaChallengeRepository;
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

    @Mock
    private AppUserRepository appUserRepository;

    @Mock
    private MfaChallengeRepository mfaChallengeRepository;

    @Mock
    private TotpMfaService totpMfaService;

    @InjectMocks
    private AuthServiceImpl authService;

    @Test
    @DisplayName("primeiro login exige configurar MFA e não emite tokens de acesso")
    void primeiroLoginExigeConfiguracaoMfa() {
        // Arrange
        LoginRequestDto request = new LoginRequestDto("admin", "Admin@123");
        AppUser user = appUser("admin", false);
        Authentication authentication = UsernamePasswordAuthenticationToken.authenticated(
                "admin",
                null,
                List.of(new SimpleGrantedAuthority("ROLE_ADMIN"))
        );
        when(authenticationManager.authenticate(any(Authentication.class)))
                .thenReturn(authentication);
        when(appUserRepository.findByUsername("admin")).thenReturn(Optional.of(user));
        when(totpMfaService.generateSecret()).thenReturn("JBSWY3DPEHPK3PXP");
        when(totpMfaService.encryptSecret("JBSWY3DPEHPK3PXP")).thenReturn("encrypted-secret");
        when(totpMfaService.createProvisioningUri("JBSWY3DPEHPK3PXP", "admin"))
                .thenReturn("otpauth://totp/SysProtect%3Aadmin");

        // Act
        AuthResponseDto response = authService.login(request);

        // Assert
        assertThat(response.stage()).isEqualTo(AuthStage.MFA_SETUP_REQUIRED);
        assertThat(response.challengeToken()).isNotBlank();
        assertThat(response.totpSecret()).isEqualTo("JBSWY3DPEHPK3PXP");
        assertThat(response.accessToken()).isNull();
        assertThat(user.getTotpSecretEncrypted()).isEqualTo("encrypted-secret");
        verify(jwtTokenProvider, never()).createToken(any(), any());
        verify(authenticationManager).authenticate(any(Authentication.class));
    }

    @Test
    @DisplayName("login de usuário com MFA habilitado exige código temporário")
    void loginComMfaHabilitadoExigeCodigo() {
        AppUser user = appUser("admin", true);
        when(authenticationManager.authenticate(any(Authentication.class)))
                .thenReturn(UsernamePasswordAuthenticationToken.authenticated(
                        "admin", null, List.of(new SimpleGrantedAuthority("ROLE_ADMIN"))));
        when(appUserRepository.findByUsername("admin")).thenReturn(Optional.of(user));

        AuthResponseDto response = authService.login(new LoginRequestDto("admin", "Admin@123"));

        assertThat(response.stage()).isEqualTo(AuthStage.MFA_REQUIRED);
        assertThat(response.challengeToken()).isNotBlank();
        assertThat(response.totpSecret()).isNull();
        assertThat(response.accessToken()).isNull();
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
        when(appUserRepository.findByUsername("admin")).thenReturn(Optional.of(appUser("admin", true)));
        when(jwtTokenProvider.createToken("admin", "ROLE_ADMIN")).thenReturn("novo-access-token");
        when(jwtTokenProvider.createRefreshToken("admin")).thenReturn("novo-refresh-token");
        when(jwtProperties.getExpirationMs()).thenReturn(900_000L);

        // Act
        AuthResponseDto response = authService.refreshToken(request);

        // Assert
        assertThat(response.accessToken()).isEqualTo("novo-access-token");
        assertThat(response.stage()).isEqualTo(AuthStage.AUTHENTICATED);
        assertThat(response.refreshToken()).isEqualTo("novo-refresh-token");
        assertThat(response.expiresIn()).isEqualTo(900L);
        verify(userDetailsService).loadUserByUsername("admin");
    }

    @Test
    @DisplayName("confirma a inscrição TOTP e emite tokens somente após código válido")
    void confirmaInscricaoMfaEEmiteTokens() {
        AppUser user = appUser("admin", false);
        user.setTotpSecretEncrypted("encrypted-secret");
        user.setRoles(Set.of(new RoleModel("ROLE_ADMIN")));
        MfaChallenge challenge = new MfaChallenge(
                user, "token-hash", MfaChallengeType.ENROLLMENT, Instant.now().plusSeconds(300));
        when(mfaChallengeRepository.findValidForUpdate(any(), any(), any(Integer.class)))
                .thenReturn(Optional.of(challenge));
        when(totpMfaService.decryptSecret("encrypted-secret")).thenReturn("totp-secret");
        when(totpMfaService.verifyCode("totp-secret", "123456", null))
                .thenReturn(OptionalLong.of(42_000L));
        when(jwtTokenProvider.createToken("admin", "ROLE_ADMIN")).thenReturn("access-token");
        when(jwtTokenProvider.createRefreshToken("admin")).thenReturn("refresh-token");
        when(jwtProperties.getExpirationMs()).thenReturn(900_000L);

        AuthResponseDto response = authService.verifyMfa(
                new MfaVerificationRequestDto("challenge", "123456"));

        assertThat(user.isMfaEnabled()).isTrue();
        assertThat(user.getMfaLastAcceptedTimeStep()).isEqualTo(42_000L);
        assertThat(response.stage()).isEqualTo(AuthStage.AUTHENTICATED);
        assertThat(response.accessToken()).isEqualTo("access-token");
        verify(mfaChallengeRepository).delete(challenge);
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

    private AppUser appUser(String username, boolean mfaEnabled) {
        AppUser user = new AppUser(username, "password-hash", username);
        user.setId(UUID.randomUUID());
        user.setMfaEnabled(mfaEnabled);
        if (mfaEnabled) {
            user.setTotpSecretEncrypted("encrypted-secret");
        }
        return user;
    }
}
