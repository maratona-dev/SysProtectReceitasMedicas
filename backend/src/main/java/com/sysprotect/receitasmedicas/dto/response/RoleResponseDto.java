package com.sysprotect.receitasmedicas.dto.response;

import java.util.UUID;

public record RoleResponseDto(

        UUID id,

        String name,

        boolean enabled
) {
}