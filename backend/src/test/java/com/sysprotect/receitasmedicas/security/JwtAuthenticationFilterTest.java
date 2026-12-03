package com.sysprotect.receitasmedicas.security;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

import jakarta.servlet.http.HttpServletRequest;

@ExtendWith(MockitoExtension.class)
class JwtAuthenticationFilterTest {

    private final JwtTokenProvider jwtTokenProvider = mock(JwtTokenProvider.class);
    private final com.sysprotect.receitasmedicas.service.CustomUserDetailsService userDetailsService =
        mock(com.sysprotect.receitasmedicas.service.CustomUserDetailsService.class);

    private final JwtAuthenticationFilter filter =
        new JwtAuthenticationFilter(jwtTokenProvider, userDetailsService);

    private HttpServletRequest request(String uri) {
        HttpServletRequest req = mock(HttpServletRequest.class);
        when(req.getRequestURI()).thenReturn(uri);
        return req;
    }

    @Test
    @DisplayName("shouldNotFilter retorna true para endpoints publicos de auth")
    void shouldNotFilterEndpointsPublicos() {
        assertThat(filter.shouldNotFilter(request("/api/v1/auth/login"))).isTrue();
        assertThat(filter.shouldNotFilter(request("/api/v1/auth/refresh"))).isTrue();
        assertThat(filter.shouldNotFilter(request("/api/v1/auth/logout"))).isTrue();
    }

    @Test
    @DisplayName("shouldNotFilter retorna false para endpoint protegido /me")
    void shouldNotFilterNaoPulaEndpointMe() {
        assertThat(filter.shouldNotFilter(request("/api/v1/auth/me"))).isFalse();
    }

    @Test
    @DisplayName("shouldNotFilter retorna false para outros endpoints da API")
    void shouldNotFilterNaoPulaOutrosEndpoints() {
        assertThat(filter.shouldNotFilter(request("/api/v1/receitas"))).isFalse();
        assertThat(filter.shouldNotFilter(request("/api/v1/pacientes"))).isFalse();
    }
}
