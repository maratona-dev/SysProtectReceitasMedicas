package com.sysprotect.receitasmedicas.dto.response;

public record LoginResponseDto(

        String accessToken,

        String tokenType,

        long expiresIn,

        String username,

        String role

) {}
