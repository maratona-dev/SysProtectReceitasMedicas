package com.sysprotect.receitasmedicas.service;

import java.util.UUID;

import org.springframework.security.authentication.AuthenticationCredentialsNotFoundException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.sysprotect.receitasmedicas.exception.RegistroNaoEncontradoException;
import com.sysprotect.receitasmedicas.exception.RegraDeNegocioException;
import com.sysprotect.receitasmedicas.model.AppUser;
import com.sysprotect.receitasmedicas.repository.AppUserRepository;

@Service
@Transactional(readOnly = true)
public class UsuarioAutenticadoService {

    private final AppUserRepository appUserRepository;

    public UsuarioAutenticadoService(AppUserRepository appUserRepository) {
        this.appUserRepository = appUserRepository;
    }

    public String obterUsernameAutenticado() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()
                || "anonymousUser".equals(authentication.getPrincipal())) {
            throw new AuthenticationCredentialsNotFoundException("Usuário não autenticado");
        }
        return authentication.getName();
    }

    public AppUser obterUsuarioAutenticado() {
        String username = obterUsernameAutenticado();
        return appUserRepository.findByUsername(username)
                .orElseThrow(() -> new RegistroNaoEncontradoException("usuario.notfound", username));
    }

    public void validarVinculoUnidadeGestora(UUID unidadeGestoraId) {
        String username = obterUsernameAutenticado();
        boolean possuiVinculo = appUserRepository
                .existsByUsernameAndUnidadesGestoras_IdAndUnidadesGestoras_AtivoTrue(username, unidadeGestoraId);

        if (!possuiVinculo) {
            throw new RegraDeNegocioException("usuario.sem.unidade.gestora", username);
        }
    }
}
