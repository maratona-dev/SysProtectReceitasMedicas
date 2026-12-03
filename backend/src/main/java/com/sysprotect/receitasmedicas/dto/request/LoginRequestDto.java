package com.sysprotect.receitasmedicas.dto.request;

import jakarta.validation.constraints.NotBlank;

public record LoginRequestDto(
        @NotBlank(message = "{auth.username.required}")
        String username,
        @NotBlank(message = "{auth.password.required}")
        String password
) {
}
