package com.sysprotect.receitasmedicas.dto.response;

import java.util.UUID;

public record UnidadeGestoraResponseDto(
        UUID id,
        String codigo,
        String nome,
        String descricao,
        Boolean ativo
) {
}