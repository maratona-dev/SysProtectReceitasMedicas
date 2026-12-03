package com.sysprotect.receitasmedicas.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationCredentialsNotFoundException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

import com.sysprotect.receitasmedicas.exception.RegistroNaoEncontradoException;
import com.sysprotect.receitasmedicas.exception.RegraDeNegocioException;
import com.sysprotect.receitasmedicas.model.AppUser;
import com.sysprotect.receitasmedicas.repository.AppUserRepository;

@ExtendWith(MockitoExtension.class)
class UsuarioAutenticadoServiceTest {

    @Mock
    private AppUserRepository appUserRepository;

    @InjectMocks
    private UsuarioAutenticadoService usuarioAutenticadoService;

    @AfterEach
    void limparContexto() {
        SecurityContextHolder.clearContext();
    }

    @Test
    @DisplayName("deve retornar username do usuario autenticado")
    void deveRetornarUsernameAutenticado() {
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken("admin", "pass", List.of()));

        String username = usuarioAutenticadoService.obterUsernameAutenticado();

        assertThat(username).isEqualTo("admin");
    }

    @Test
    @DisplayName("deve lancar excecao quando nao houver autenticacao no contexto")
    void deveLancarExcecaoQuandoNaoAutenticado() {
        assertThatThrownBy(() -> usuarioAutenticadoService.obterUsernameAutenticado())
                .isInstanceOf(AuthenticationCredentialsNotFoundException.class);
    }

    @Test
    @DisplayName("deve obter AppUser autenticado com sucesso")
    void deveObterUsuarioAutenticadoComSucesso() {
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken("admin", "pass", List.of()));
        AppUser user = new AppUser("admin", "hash", "Admin");
        when(appUserRepository.findByUsername("admin")).thenReturn(Optional.of(user));

        AppUser resultado = usuarioAutenticadoService.obterUsuarioAutenticado();

        assertThat(resultado).isEqualTo(user);
    }

    @Test
    @DisplayName("deve lancar excecao quando usuario autenticado nao existe no banco")
    void deveLancarExcecaoQuandoUsuarioNaoEncontradoNoBanco() {
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken("admin", "pass", List.of()));
        when(appUserRepository.findByUsername("admin")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> usuarioAutenticadoService.obterUsuarioAutenticado())
                .isInstanceOf(RegistroNaoEncontradoException.class);
    }

    @Test
    @DisplayName("deve validar vinculo ativo com unidade gestora sem erro")
    void deveValidarVinculoComSucesso() {
        UUID unidadeId = UUID.randomUUID();
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken("admin", "pass", List.of()));
        when(appUserRepository.existsByUsernameAndUnidadesGestoras_IdAndUnidadesGestoras_AtivoTrue(
                "admin", unidadeId)).thenReturn(true);

        usuarioAutenticadoService.validarVinculoUnidadeGestora(unidadeId);
    }

    @Test
    @DisplayName("deve lancar excecao quando usuario nao possui vinculo ativo com unidade gestora")
    void deveLancarExcecaoQuandoSemVinculoComUnidadeGestora() {
        UUID unidadeId = UUID.randomUUID();
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken("user", "pass", List.of()));
        when(appUserRepository.existsByUsernameAndUnidadesGestoras_IdAndUnidadesGestoras_AtivoTrue(
                "user", unidadeId)).thenReturn(false);

        assertThatThrownBy(() -> usuarioAutenticadoService.validarVinculoUnidadeGestora(unidadeId))
                .isInstanceOf(RegraDeNegocioException.class);
    }
}
