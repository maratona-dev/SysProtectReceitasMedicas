package com.sysprotect.receitasmedicas.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record MfaVerificationRequestDto(
        @NotBlank
        @Size(max = 128)
        String challengeToken,

        @NotBlank
        @Pattern(regexp = "\\d{6}", message = "O código deve conter seis dígitos")
        String code
) {
}
