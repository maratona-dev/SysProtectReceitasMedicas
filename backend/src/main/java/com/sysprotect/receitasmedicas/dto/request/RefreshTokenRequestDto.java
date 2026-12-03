package com.sysprotect.receitasmedicas.dto.request;

import jakarta.validation.constraints.NotBlank;

public record RefreshTokenRequestDto(
        @NotBlank(message = "{auth.refresh-token.required}")
        String refreshToken
) {
}
