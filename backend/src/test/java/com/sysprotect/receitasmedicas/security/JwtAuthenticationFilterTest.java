package com.sysprotect.receitasmedicas.security;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.concurrent.atomic.AtomicBoolean;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import com.sysprotect.receitasmedicas.service.CustomUserDetailsService;

import jakarta.servlet.FilterChain;

@ExtendWith(MockitoExtension.class)
@DisplayName("Testes do JwtAuthenticationFilter")
class JwtAuthenticationFilterTest {

    @Mock
    private JwtTokenProvider jwtTokenProvider;

    @Mock
    private CustomUserDetailsService userDetailsService;

    @InjectMocks
    private JwtAuthenticationFilter filter;

    @AfterEach
    void limparContextoDeSeguranca() {
        SecurityContextHolder.clearContext();
    }

    @Test
    @DisplayName("Deve autenticar usuário quando o token é válido")
    void deveAutenticarUsuarioComTokenValido() throws Exception {
        // Arrange
        MockHttpServletRequest request = novaRequisicao("GET", "/api/v1/pacientes");
        MockHttpServletResponse response = new MockHttpServletResponse();
        AtomicBoolean cadeiaExecutada = new AtomicBoolean(false);
        FilterChain cadeia = (req, res) -> cadeiaExecutada.set(true);
        UserDetails usuario = User.withUsername("ana")
                .password("hash")
                .authorities(
                        new SimpleGrantedAuthority("ROLE_USER"),
                        new SimpleGrantedAuthority("ROLE_ADMIN")
                )
                .build();
        when(jwtTokenProvider.resolveToken(request)).thenReturn("token-curto");
        when(jwtTokenProvider.validateAccessToken("token-curto")).thenReturn(true);
        when(jwtTokenProvider.getUsername("token-curto")).thenReturn("ana");
        when(userDetailsService.loadUserByUsername("ana")).thenReturn(usuario);

        // Act
        filter.doFilter(request, response, cadeia);

        // Assert
        assertThat(cadeiaExecutada).isTrue();
        assertThat(SecurityContextHolder.getContext().getAuthentication()).isNotNull();
        assertThat(SecurityContextHolder.getContext().getAuthentication().getPrincipal()).isEqualTo(usuario);
        assertThat(SecurityContextHolder.getContext().getAuthentication().getAuthorities())
                .extracting("authority")
                .containsExactlyInAnyOrder("ROLE_USER", "ROLE_ADMIN");
        verify(userDetailsService).loadUserByUsername("ana");
    }

    @Test
    @DisplayName("Deve continuar sem autenticar quando o token é inválido")
    void deveContinuarComTokenInvalido() throws Exception {
        // Arrange
        MockHttpServletRequest request = novaRequisicao("GET", "/api/v1/pacientes");
        MockHttpServletResponse response = new MockHttpServletResponse();
        AtomicBoolean cadeiaExecutada = new AtomicBoolean(false);
        FilterChain cadeia = (req, res) -> cadeiaExecutada.set(true);
        when(jwtTokenProvider.resolveToken(request)).thenReturn("token-invalido");
        when(jwtTokenProvider.validateAccessToken("token-invalido")).thenReturn(false);

        // Act
        filter.doFilter(request, response, cadeia);

        // Assert
        assertThat(cadeiaExecutada).isTrue();
        assertThat(SecurityContextHolder.getContext().getAuthentication()).isNull();
        verify(userDetailsService, never()).loadUserByUsername("ana");
    }

    @Test
    @DisplayName("Deve continuar sem autenticar quando não há token")
    void deveContinuarSemToken() throws Exception {
        // Arrange
        MockHttpServletRequest request = novaRequisicao("GET", "/api/v1/pacientes");
        MockHttpServletResponse response = new MockHttpServletResponse();
        AtomicBoolean cadeiaExecutada = new AtomicBoolean(false);
        FilterChain cadeia = (req, res) -> cadeiaExecutada.set(true);
        when(jwtTokenProvider.resolveToken(request)).thenReturn(null);

        // Act
        filter.doFilter(request, response, cadeia);

        // Assert
        assertThat(cadeiaExecutada).isTrue();
        assertThat(SecurityContextHolder.getContext().getAuthentication()).isNull();
        verify(jwtTokenProvider, never()).validateAccessToken("token");
    }

    @Test
    @DisplayName("Deve ignorar requisição OPTIONS")
    void deveIgnorarRequisicaoOptions() throws Exception {
        // Arrange
        MockHttpServletRequest request = novaRequisicao("OPTIONS", "/api/v1/pacientes");
        MockHttpServletResponse response = new MockHttpServletResponse();
        AtomicBoolean cadeiaExecutada = new AtomicBoolean(false);
        FilterChain cadeia = (req, res) -> cadeiaExecutada.set(true);

        // Act
        filter.doFilter(request, response, cadeia);

        // Assert
        assertThat(cadeiaExecutada).isTrue();
        verify(jwtTokenProvider, never()).resolveToken(request);
    }

    @Test
    @DisplayName("Deve ignorar rotas públicas configuradas")
    void deveIgnorarRotasPublicas() throws Exception {
        // Arrange
        MockHttpServletResponse response = new MockHttpServletResponse();
        String[] rotas = {
                "/api/v1/auth/login",
                "/swagger-ui/index.html",
                "/v3/api-docs",
                "/h2-console"
        };

        // Act
        for (String rota : rotas) {
            MockHttpServletRequest request = novaRequisicao("GET", rota);
            AtomicBoolean cadeiaExecutada = new AtomicBoolean(false);
            filter.doFilter(request, response, (req, res) -> cadeiaExecutada.set(true));

            // Assert
            assertThat(cadeiaExecutada).as("rota %s", rota).isTrue();
            verify(jwtTokenProvider, never()).resolveToken(request);
        }
    }

    @Test
    @DisplayName("Propaga falhas inesperadas ao carregar usuário")
    void propagaFalhaInesperadaAoCarregarUsuario() {
        // Arrange
        MockHttpServletRequest request = novaRequisicao("GET", "/api/v1/pacientes");
        MockHttpServletResponse response = new MockHttpServletResponse();
        AtomicBoolean cadeiaExecutada = new AtomicBoolean(false);
        FilterChain cadeia = (req, res) -> cadeiaExecutada.set(true);
        when(jwtTokenProvider.resolveToken(request)).thenReturn("token-valido");
        when(jwtTokenProvider.validateAccessToken("token-valido")).thenReturn(true);
        when(jwtTokenProvider.getUsername("token-valido")).thenReturn("ana");
        doThrow(new IllegalStateException("falha de usuário"))
                .when(userDetailsService).loadUserByUsername("ana");

        // Act
        assertThatThrownBy(() -> filter.doFilter(request, response, cadeia))
                .isInstanceOf(IllegalStateException.class)
                .hasMessage("falha de usuário");
        assertThat(cadeiaExecutada).isFalse();
    }

    @Test
    @DisplayName("Não autentica usuário desabilitado mesmo com access token válido")
    void naoAutenticaUsuarioDesabilitado() throws Exception {
        MockHttpServletRequest request = novaRequisicao("GET", "/api/v1/pacientes");
        MockHttpServletResponse response = new MockHttpServletResponse();
        UserDetails usuarioDesabilitado = User.withUsername("ana")
                .password("hash")
                .authorities("ROLE_USER")
                .disabled(true)
                .build();
        when(jwtTokenProvider.resolveToken(request)).thenReturn("token-valido");
        when(jwtTokenProvider.validateAccessToken("token-valido")).thenReturn(true);
        when(jwtTokenProvider.getUsername("token-valido")).thenReturn("ana");
        when(userDetailsService.loadUserByUsername("ana")).thenReturn(usuarioDesabilitado);

        filter.doFilter(request, response, (req, res) -> {
        });

        assertThat(SecurityContextHolder.getContext().getAuthentication()).isNull();
    }

    @Test
    @DisplayName("Continua sem autenticar quando o usuário do token não existe mais")
    void naoAutenticaUsuarioRemovido() throws Exception {
        MockHttpServletRequest request = novaRequisicao("GET", "/api/v1/pacientes");
        MockHttpServletResponse response = new MockHttpServletResponse();
        when(jwtTokenProvider.resolveToken(request)).thenReturn("token-valido");
        when(jwtTokenProvider.validateAccessToken("token-valido")).thenReturn(true);
        when(jwtTokenProvider.getUsername("token-valido")).thenReturn("ana");
        when(userDetailsService.loadUserByUsername("ana"))
                .thenThrow(new UsernameNotFoundException("ana"));

        filter.doFilter(request, response, (req, res) -> {
        });

        assertThat(SecurityContextHolder.getContext().getAuthentication()).isNull();
    }

    private MockHttpServletRequest novaRequisicao(String metodo, String uri) {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setMethod(metodo);
        request.setRequestURI(uri);
        return request;
    }
}
