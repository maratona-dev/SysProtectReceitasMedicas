package com.sysprotect.receitasmedicas.dto.response;

import com.sysprotect.receitasmedicas.enums.StatusProcessamentoReceita;
import java.time.LocalDateTime;
import java.util.UUID;

public record ReceitaImagemProcessamentoResponseDto(
        UUID receitaId,
        StatusProcessamentoReceita status,
        String textoOcr,
        String resultadoGemini,
        int tentativas,
        String erro,
        LocalDateTime atualizadoEm) {
}
