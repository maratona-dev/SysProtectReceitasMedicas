package com.sysprotect.receitasmedicas.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;
import java.util.Set;
import java.util.UUID;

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

import com.sysprotect.receitasmedicas.config.JwtProperties;
import com.sysprotect.receitasmedicas.dto.request.LoginRequestDto;
import com.sysprotect.receitasmedicas.dto.request.RefreshTokenRequestDto;
import com.sysprotect.receitasmedicas.dto.response.AuthResponseDto;
import com.sysprotect.receitasmedicas.dto.response.UnidadeGestoraResponseDto;
import com.sysprotect.receitasmedicas.dto.response.UsuarioResumoResponseDto;
import com.sysprotect.receitasmedicas.exception.RegraDeNegocioException;
import com.sysprotect.receitasmedicas.mapper.AppUserMapper;
import com.sysprotect.receitasmedicas.mapper.UnidadeGestoraMapper;
import com.sysprotect.receitasmedicas.model.AppUser;
import com.sysprotect.receitasmedicas.model.RoleModel;
import com.sysprotect.receitasmedicas.model.UnidadeGestora;
import com.sysprotect.receitasmedicas.repository.AppUserRepository;
import com.sysprotect.receitasmedicas.security.JwtTokenProvider;

@ExtendWith(MockitoExtension.class)
class AuthServiceImplTest {

    @Mock
    private AuthenticationManager authenticationManager;

    @Mock
    private AppUserRepository appUserRepository;

    @Mock
    private JwtTokenProvider jwtTokenProvider;

    @Mock
    private JwtProperties jwtProperties;

    @Mock
    private AppUserMapper appUserMapper;

    @Mock
    private UnidadeGestoraMapper unidadeGestoraMapper;

    @InjectMocks
    private AuthServiceImpl authService;

    @Test
    @DisplayName("deve autenticar usuario e retornar tokens JWT no login")
    void deveRealizarLoginComSucesso() {
        LoginRequestDto request = new LoginRequestDto("admin", "Admin@123");
        AppUser user = criarUsuario(true);
        UsuarioResumoResponseDto resumo = new UsuarioResumoResponseDto(user.getId(), "admin", "Administrator");
        UnidadeGestora ug = user.getUnidadesGestoras().iterator().next();
        UnidadeGestoraResponseDto ugDto = new UnidadeGestoraResponseDto(ug.getId(), "UG-001", "Sobral", "Desc", true);

        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenReturn(mock(Authentication.class));
        when(appUserRepository.findComDetalhesByUsername("admin")).thenReturn(Optional.of(user));
        when(unidadeGestoraMapper.toResponse(ug)).thenReturn(ugDto);
        when(appUserMapper.toResumo(user)).thenReturn(resumo);
        when(jwtTokenProvider.createToken(eq("admin"), any(Set.class))).thenReturn("access-jwt");
        when(jwtTokenProvider.createRefreshToken("admin")).thenReturn("refresh-jwt");
        when(jwtProperties.getExpirationMs()).thenReturn(900000L);

        AuthResponseDto resposta = authService.login(request);

        assertThat(resposta.accessToken()).isEqualTo("access-jwt");
        assertThat(resposta.refreshToken()).isEqualTo("refresh-jwt");
        assertThat(resposta.tokenType()).isEqualTo("Bearer");
        assertThat(resposta.expiresInMs()).isEqualTo(900000L);
        assertThat(resposta.usuario()).isEqualTo(resumo);
        assertThat(resposta.roles()).containsExactly("ROLE_ADMIN");
        assertThat(resposta.unidadesGestoras()).containsExactly(ugDto);
        verify(authenticationManager).authenticate(any(UsernamePasswordAuthenticationToken.class));
    }

    @Test
    @DisplayName("deve propagar BadCredentialsException quando credenciais forem invalidas")
    void devePropagarExcecaoQuandoCredenciaisInvalidas() {
        LoginRequestDto request = new LoginRequestDto("admin", "errada");
        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenThrow(new BadCredentialsException("Bad credentials"));

        assertThatThrownBy(() -> authService.login(request))
                .isInstanceOf(BadCredentialsException.class);
    }

    @Test
    @DisplayName("deve renovar tokens quando refresh token valido")
    void deveRenovarTokenComSucesso() {
        RefreshTokenRequestDto request = new RefreshTokenRequestDto("refresh-valido");
        AppUser user = criarUsuario(true);
        UsuarioResumoResponseDto resumo = new UsuarioResumoResponseDto(user.getId(), "admin", "Administrator");
        UnidadeGestora ug = user.getUnidadesGestoras().iterator().next();
        UnidadeGestoraResponseDto ugDto = new UnidadeGestoraResponseDto(ug.getId(), "UG-001", "Sobral", "Desc", true);

        when(jwtTokenProvider.isRefreshToken("refresh-valido")).thenReturn(true);
        when(jwtTokenProvider.getUsername("refresh-valido")).thenReturn("admin");
        when(appUserRepository.findComDetalhesByUsername("admin")).thenReturn(Optional.of(user));
        when(unidadeGestoraMapper.toResponse(ug)).thenReturn(ugDto);
        when(appUserMapper.toResumo(user)).thenReturn(resumo);
        when(jwtTokenProvider.createToken(eq("admin"), any(Set.class))).thenReturn("novo-access");
        when(jwtTokenProvider.createRefreshToken("admin")).thenReturn("novo-refresh");
        when(jwtProperties.getExpirationMs()).thenReturn(900000L);

        AuthResponseDto resposta = authService.refresh(request);

        assertThat(resposta.accessToken()).isEqualTo("novo-access");
        assertThat(resposta.refreshToken()).isEqualTo("novo-refresh");
    }

    @Test
    @DisplayName("deve lancar excecao quando refresh token invalido")
    void deveLancarExcecaoQuandoRefreshTokenInvalido() {
        RefreshTokenRequestDto request = new RefreshTokenRequestDto("token-invalido");
        when(jwtTokenProvider.isRefreshToken("token-invalido")).thenReturn(false);

        assertThatThrownBy(() -> authService.refresh(request))
                .isInstanceOf(RegraDeNegocioException.class);
    }

    @Test
    @DisplayName("deve lancar excecao ao renovar token de usuario desabilitado")
    void deveLancarExcecaoQuandoUsuarioDesabilitadoNoRefresh() {
        RefreshTokenRequestDto request = new RefreshTokenRequestDto("refresh-valido");
        AppUser user = criarUsuario(false);

        when(jwtTokenProvider.isRefreshToken("refresh-valido")).thenReturn(true);
        when(jwtTokenProvider.getUsername("refresh-valido")).thenReturn("admin");
        when(appUserRepository.findComDetalhesByUsername("admin")).thenReturn(Optional.of(user));

        assertThatThrownBy(() -> authService.refresh(request))
                .isInstanceOf(RegraDeNegocioException.class);
    }

    private AppUser criarUsuario(boolean enabled) {
        AppUser user = new AppUser("admin", "hash", "Administrator");
        user.setId(UUID.randomUUID());
        user.setEnabled(enabled);

        RoleModel roleAtiva = new RoleModel("ROLE_ADMIN", true);
        roleAtiva.setId(UUID.randomUUID());
        RoleModel roleInativa = new RoleModel("ROLE_INATIVA", false);
        roleInativa.setId(UUID.randomUUID());
        user.setRoles(Set.of(roleAtiva, roleInativa));

        UnidadeGestora ugAtiva = new UnidadeGestora();
        ugAtiva.setId(UUID.randomUUID());
        ugAtiva.setCodigo("UG-001");
        ugAtiva.setNome("Sobral");
        ugAtiva.setAtivo(true);
        user.setUnidadesGestoras(Set.of(ugAtiva));

        return user;
    }
}
