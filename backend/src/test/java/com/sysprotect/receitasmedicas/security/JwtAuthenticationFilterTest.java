package com.sysprotect.receitasmedicas.security;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;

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
class JwtAuthenticationFilterTest {

    @Mock
    private JwtTokenProvider jwtTokenProvider;

    @Mock
    private CustomUserDetailsService userDetailsService;

    @InjectMocks
    private JwtAuthenticationFilter jwtAuthenticationFilter;

    @AfterEach
    void limparContexto() {
        SecurityContextHolder.clearContext();
    }

    @Test
    @DisplayName("doFilterInternal deve ignorar verificacao de token para requisicao OPTIONS")
    void deveIgnorarTokenEmRequisicaoOptions() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest("OPTIONS", "/api/v1/pacientes");
        MockHttpServletResponse response = new MockHttpServletResponse();
        FilterChain filterChain = mock(FilterChain.class);

        jwtAuthenticationFilter.doFilterInternal(request, response, filterChain);

        verify(jwtTokenProvider, never()).resolveToken(request);
        verify(filterChain).doFilter(request, response);
        assertThat(SecurityContextHolder.getContext().getAuthentication()).isNull();
    }

    @Test
    @DisplayName("doFilterInternal deve autenticar usuario quando token JWT valido")
    void deveAutenticarUsuarioQuandoTokenValido() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/api/v1/pacientes");
        MockHttpServletResponse response = new MockHttpServletResponse();
        FilterChain filterChain = mock(FilterChain.class);

        UserDetails userDetails = new User(
                "admin",
                "encoded",
                List.of(new SimpleGrantedAuthority("ROLE_ADMIN"))
        );

        when(jwtTokenProvider.resolveToken(request)).thenReturn("token-valido");
        when(jwtTokenProvider.validateToken("token-valido")).thenReturn(true);
        when(jwtTokenProvider.getUsername("token-valido")).thenReturn("admin");
        when(userDetailsService.loadUserByUsername("admin")).thenReturn(userDetails);

        jwtAuthenticationFilter.doFilterInternal(request, response, filterChain);

        var auth = SecurityContextHolder.getContext().getAuthentication();
        assertThat(auth).isNotNull();
        assertThat(auth.getName()).isEqualTo("admin");
        assertThat(auth.getAuthorities()).hasSize(1);
        verify(filterChain).doFilter(request, response);
    }

    @Test
    @DisplayName("doFilterInternal nao deve autenticar quando token invalido")
    void naoDeveAutenticarQuandoTokenInvalido() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/api/v1/pacientes");
        MockHttpServletResponse response = new MockHttpServletResponse();
        FilterChain filterChain = mock(FilterChain.class);

        when(jwtTokenProvider.resolveToken(request)).thenReturn("token-invalido");
        when(jwtTokenProvider.validateToken("token-invalido")).thenReturn(false);

        jwtAuthenticationFilter.doFilterInternal(request, response, filterChain);

        assertThat(SecurityContextHolder.getContext().getAuthentication()).isNull();
        verify(userDetailsService, never()).loadUserByUsername(org.mockito.ArgumentMatchers.anyString());
        verify(filterChain).doFilter(request, response);
    }

    @Test
    @DisplayName("doFilterInternal deve limpar contexto quando ocorrer excecao ao carregar usuario")
    void deveLimparContextoQuandoOcorrerExcecao() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/api/v1/pacientes");
        MockHttpServletResponse response = new MockHttpServletResponse();
        FilterChain filterChain = mock(FilterChain.class);

        when(jwtTokenProvider.resolveToken(request)).thenReturn("token-valido");
        when(jwtTokenProvider.validateToken("token-valido")).thenReturn(true);
        when(jwtTokenProvider.getUsername("token-valido")).thenReturn("inexistente");
        when(userDetailsService.loadUserByUsername("inexistente"))
                .thenThrow(new RuntimeException("Usuario nao encontrado"));

        jwtAuthenticationFilter.doFilterInternal(request, response, filterChain);

        assertThat(SecurityContextHolder.getContext().getAuthentication()).isNull();
        verify(filterChain).doFilter(request, response);
    }

    @Test
    @DisplayName("shouldNotFilter deve retornar true para rotas publicas configuradas")
    void devePularFiltroParaRotasPublicas() {
        assertThat(jwtAuthenticationFilter.shouldNotFilter(
                new MockHttpServletRequest("POST", "/api/v1/auth/login"))).isTrue();
        assertThat(jwtAuthenticationFilter.shouldNotFilter(
                new MockHttpServletRequest("GET", "/swagger-ui/index.html"))).isTrue();
        assertThat(jwtAuthenticationFilter.shouldNotFilter(
                new MockHttpServletRequest("GET", "/v3/api-docs"))).isTrue();
        assertThat(jwtAuthenticationFilter.shouldNotFilter(
                new MockHttpServletRequest("GET", "/h2-console/"))).isTrue();
        assertThat(jwtAuthenticationFilter.shouldNotFilter(
                new MockHttpServletRequest("GET", "/api/v1/pacientes"))).isFalse();
    }
}
