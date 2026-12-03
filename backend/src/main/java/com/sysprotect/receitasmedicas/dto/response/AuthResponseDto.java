package com.sysprotect.receitasmedicas.dto.response;

public record AuthResponseDto(
        String accessToken,
        String refreshToken,
        String tokenType,
        long expiresIn
) {
}
