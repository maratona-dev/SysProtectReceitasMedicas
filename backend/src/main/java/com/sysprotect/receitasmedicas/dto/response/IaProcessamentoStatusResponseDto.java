package com.sysprotect.receitasmedicas.dto.response;

import com.sysprotect.receitasmedicas.enums.StatusIaProcessamento;
import java.time.LocalDateTime;
import java.util.UUID;

public record IaProcessamentoStatusResponseDto(
        UUID sguid,
        UUID receitaId,
        StatusIaProcessamento status,
        IaResultadoResponseDto resultado,
        String erro,
        int tentativas,
        LocalDateTime criadoEm,
        LocalDateTime atualizadoEm
) {
}
