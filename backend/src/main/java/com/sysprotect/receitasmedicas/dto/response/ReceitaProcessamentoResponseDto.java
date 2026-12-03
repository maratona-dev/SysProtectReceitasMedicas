package com.sysprotect.receitasmedicas.dto.response;

import com.sysprotect.receitasmedicas.enums.StatusProcessamentoReceita;
import java.util.UUID;

public record ReceitaProcessamentoResponseDto(
        UUID receitaId,
        String codigoReceita,
        StatusProcessamentoReceita status) {
}
