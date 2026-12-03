package com.sysprotect.receitasmedicas.dto.request;

import java.util.Set;
import java.util.UUID;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;

public record UsuarioCreateRequestDto(
        @NotBlank @Size(max = 255) String username,
        @NotBlank @Size(min = 8, max = 100) String password,
        @NotBlank @Size(max = 255) String fullName,
        Boolean enabled,
        @NotEmpty Set<UUID> roleIds,
        Set<UUID> unidadesGestorasIds) {
}
