
package com.sysprotect.receitasmedicas.security;

import static org.assertj.core.api.Assertions.assertThat;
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

        String token = "token-valido-com-mais-de-vinte-caracteres";

        UserDetails usuario = User.withUsername("ana")
                .password("hash")
                .authorities(
                        new SimpleGrantedAuthority("ROLE_USER"),
                        new SimpleGrantedAuthority("ROLE_ADMIN")
                )
                .build();

        when(jwtTokenProvider.resolveToken(request)).thenReturn(token);
        when(jwtTokenProvider.validateToken(token)).thenReturn(true);
        when(jwtTokenProvider.getUsername(token)).thenReturn("ana");
        when(userDetailsService.loadUserByUsername("ana")).thenReturn(usuario);

        // Act
        filter.doFilter(request, response, cadeia);

        // Assert
        assertThat(cadeiaExecutada).isTrue();
        assertThat(SecurityContextHolder.getContext().getAuthentication()).isNotNull();
        assertThat(SecurityContextHolder.getContext().getAuthentication().getPrincipal())
                .isEqualTo(usuario);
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
        when(jwtTokenProvider.validateToken("token-invalido")).thenReturn(false);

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

        verify(jwtTokenProvider, never()).validateToken("token");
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
        String[] rotas = {
                "/api/v1/auth/login",
                "/api/v1/auth/refresh",
                "/api/v1/auth/logout",
                "/swagger-ui/index.html",
                "/v3/api-docs",
                "/h2-console"
        };

        // Act
        for (String rota : rotas) {
            MockHttpServletRequest request = novaRequisicao("GET", rota);
            MockHttpServletResponse response = new MockHttpServletResponse();
            AtomicBoolean cadeiaExecutada = new AtomicBoolean(false);

            filter.doFilter(request, response,
                    (req, res) -> cadeiaExecutada.set(true));

            // Assert
            assertThat(cadeiaExecutada).as("rota %s", rota).isTrue();

            verify(jwtTokenProvider, never()).resolveToken(request);
        }
    }

    @Test
    @DisplayName("Não deve ignorar endpoint protegido /me")
    void naoDeveIgnorarEndpointMe() {
        // Arrange
        MockHttpServletRequest request =
                novaRequisicao("GET", "/api/v1/auth/me");

        // Act
        boolean resultado = filter.shouldNotFilter(request);

        // Assert
        assertThat(resultado).isFalse();
    }

    @Test
    @DisplayName("Não deve ignorar outros endpoints protegidos")
    void naoDeveIgnorarOutrosEndpointsProtegidos() {
        // Arrange
        MockHttpServletRequest receitas =
                novaRequisicao("GET", "/api/v1/receitas");

        MockHttpServletRequest pacientes =
                novaRequisicao("GET", "/api/v1/pacientes");

        // Act
        boolean resultadoReceitas = filter.shouldNotFilter(receitas);
        boolean resultadoPacientes = filter.shouldNotFilter(pacientes);

        // Assert
        assertThat(resultadoReceitas).isFalse();
        assertThat(resultadoPacientes).isFalse();
    }

    @Test
    @DisplayName("Deve continuar a cadeia quando ocorre erro ao carregar usuário")
    void deveContinuarQuandoFalhaCarregarUsuario() throws Exception {
        // Arrange
        MockHttpServletRequest request = novaRequisicao("GET", "/api/v1/pacientes");
        MockHttpServletResponse response = new MockHttpServletResponse();
        AtomicBoolean cadeiaExecutada = new AtomicBoolean(false);
        FilterChain cadeia = (req, res) -> cadeiaExecutada.set(true);

        String token = "token-valido-com-mais-de-vinte-caracteres";

        when(jwtTokenProvider.resolveToken(request)).thenReturn(token);
        when(jwtTokenProvider.validateToken(token)).thenReturn(true);
        when(jwtTokenProvider.getUsername(token)).thenReturn("ana");

        doThrow(new IllegalStateException("falha de usuário"))
                .when(userDetailsService).loadUserByUsername("ana");

        // Act
        filter.doFilter(request, response, cadeia);

        // Assert
        assertThat(cadeiaExecutada).isTrue();
        assertThat(SecurityContextHolder.getContext().getAuthentication()).isNull();
    }

    private MockHttpServletRequest novaRequisicao(String metodo, String uri) {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setMethod(metodo);
        request.setRequestURI(uri);
        return request;
    }
}
