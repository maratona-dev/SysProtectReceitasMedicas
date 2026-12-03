package com.sysprotect.receitasmedicas.dto.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.sysprotect.receitasmedicas.enums.AuthStage;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record AuthResponseDto(
        AuthStage stage,
        String challengeToken,
        String totpSecret,
        String otpauthUri,
        String accessToken,
        String refreshToken,
        String tokenType,
        Long expiresIn
) {
}
