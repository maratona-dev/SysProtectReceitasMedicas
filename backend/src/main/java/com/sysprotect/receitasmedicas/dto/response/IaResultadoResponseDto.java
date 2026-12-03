package com.sysprotect.receitasmedicas.dto.response;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

public record IaResultadoResponseDto(
        UUID sguid,
        UUID receitaId,
        String codigoReceita,
        String status,
        boolean fraude,
        BigDecimal confianca,
        List<FraudeDto> fraudes,
        String mensagem
) {

    public record FraudeDto(
            UUID tipoFraudeId,
            String codigo,
            String descricao,
            Integer severidade,
            String evidencia
    ) {
    }
}