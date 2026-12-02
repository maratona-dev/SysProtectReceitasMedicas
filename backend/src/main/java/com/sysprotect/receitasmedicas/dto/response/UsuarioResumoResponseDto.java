package com.sysprotect.receitasmedicas.dto.response;

import java.util.UUID;

public record UsuarioResumoResponseDto(
        UUID id,
        String username,
        String fullName
) {
}