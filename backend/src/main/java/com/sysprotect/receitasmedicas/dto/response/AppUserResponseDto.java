package com.sysprotect.receitasmedicas.dto.response;

import java.util.Set;
import java.util.UUID;

public record AppUserResponseDto(

        UUID id,

        String username,

        String fullName,

        boolean enabled,

        Set<RoleResponseDto> roles,

        Set<UnidadeGestoraResponseDto> unidadesGestoras
) {
}