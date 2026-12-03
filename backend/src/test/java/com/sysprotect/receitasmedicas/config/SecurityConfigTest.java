package com.sysprotect.receitasmedicas.config;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.ProviderManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.boot.web.servlet.FilterRegistrationBean;

import com.sysprotect.receitasmedicas.service.CustomUserDetailsService;
import com.sysprotect.receitasmedicas.security.JwtAuthenticationFilter;
import com.sysprotect.receitasmedicas.security.AuditLoggingFilter;

@ExtendWith(MockitoExtension.class)
@DisplayName("Testes do SecurityConfig")
class SecurityConfigTest {

    @Mock
    private JwtAuthenticationFilter jwtAuthenticationFilter;

    @Mock
    private AuditLoggingFilter auditLoggingFilter;

    @Mock
    private CustomUserDetailsService userDetailsService;

    @Test
    @DisplayName("SecurityConfig - passwordEncoder retorna BCryptPasswordEncoder")
    void passwordEncoderTest() throws Exception {
        SecurityConfig config = new SecurityConfig(jwtAuthenticationFilter, auditLoggingFilter, userDetailsService);
        PasswordEncoder encoder = config.passwordEncoder();

        assertThat(encoder).isInstanceOf(BCryptPasswordEncoder.class);
    }

    @Test
    @DisplayName("SecurityConfig - authenticationProvider retorna DaoAuthenticationProvider configurado")
    void authenticationProviderTest() throws Exception {
        SecurityConfig config = new SecurityConfig(jwtAuthenticationFilter, auditLoggingFilter, userDetailsService);
        DaoAuthenticationProvider provider = config.authenticationProvider();

        assertThat(provider).isNotNull();
        assertThat(provider).isInstanceOf(DaoAuthenticationProvider.class);
    }

    @Test
    @DisplayName("SecurityConfig - authenticationProvider autentica usuario com sucesso")
    void authenticationProviderAuthenticatesSuccessfully() throws Exception {
        SecurityConfig config = new SecurityConfig(jwtAuthenticationFilter, auditLoggingFilter, userDetailsService);
        DaoAuthenticationProvider provider = config.authenticationProvider();

        PasswordEncoder passwordEncoder = config.passwordEncoder();
        String encodedPassword = passwordEncoder.encode("senha123");

        UserDetails userDetails = User.builder()
                .username("usuario")
                .password(encodedPassword)
                .roles("USER")
                .build();

        when(userDetailsService.loadUserByUsername("usuario")).thenReturn(userDetails);

        AuthenticationManager authenticationManager = new ProviderManager(provider);

        UsernamePasswordAuthenticationToken token =
                new UsernamePasswordAuthenticationToken("usuario", "senha123");

        Authentication authentication = authenticationManager.authenticate(token);

        assertThat(authentication).isNotNull();
        assertThat(authentication.isAuthenticated()).isTrue();
        assertThat(authentication.getName()).isEqualTo("usuario");
    }

    @Test
    @DisplayName("SecurityConfig - authenticationManager delega para configuration")
    void authenticationManagerTest() throws Exception {
        AuthenticationConfiguration configuration = mock(AuthenticationConfiguration.class);
        AuthenticationManager manager = mock(AuthenticationManager.class);
        when(configuration.getAuthenticationManager()).thenReturn(manager);

        SecurityConfig config = new SecurityConfig(jwtAuthenticationFilter, auditLoggingFilter, userDetailsService);
        AuthenticationManager result = config.authenticationManager(configuration);

        assertThat(result).isEqualTo(manager);
    }

    @Test
    @DisplayName("SecurityConfig - corsConfigurationSource configurado")
    void corsConfigurationSourceTest() throws Exception {
        SecurityConfig config = new SecurityConfig(jwtAuthenticationFilter, auditLoggingFilter, userDetailsService);
        var source = config.corsConfigurationSource();

        assertThat(source).isNotNull();
    }

    @Test
    @DisplayName("SecurityConfig - mantém o filtro JWT apenas na cadeia de segurança")
    void jwtFilterServletRegistrationIsDisabled() {
        // Arrange
        SecurityConfig config = new SecurityConfig(jwtAuthenticationFilter, auditLoggingFilter, userDetailsService);

        // Act
        FilterRegistrationBean<JwtAuthenticationFilter> registration =
                config.jwtFilterServletRegistration();

        // Assert
        assertThat(registration.isEnabled()).isFalse();
        assertThat(registration.getFilter()).isSameAs(jwtAuthenticationFilter);
    }

    @Test
    @DisplayName("SecurityConfig - mantém o filtro de auditoria apenas na cadeia de segurança")
    void auditFilterServletRegistrationIsDisabled() {
        SecurityConfig config = new SecurityConfig(jwtAuthenticationFilter, auditLoggingFilter, userDetailsService);

        FilterRegistrationBean<AuditLoggingFilter> registration =
                config.auditFilterServletRegistration();

        assertThat(registration.isEnabled()).isFalse();
        assertThat(registration.getFilter()).isSameAs(auditLoggingFilter);
    }
}
