package com.sysprotect.receitasmedicas.dto.response;

import java.util.Set;

public record AuthResponseDto(
        String accessToken,
        String refreshToken,
        String tokenType,
        long expiresInMs,
        UsuarioResumoResponseDto usuario,
        Set<String> roles,
        Set<UnidadeGestoraResponseDto> unidadesGestoras
) {}
