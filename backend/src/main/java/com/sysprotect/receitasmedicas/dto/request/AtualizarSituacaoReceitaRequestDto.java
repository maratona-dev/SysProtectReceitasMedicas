package com.sysprotect.receitasmedicas.dto.request;

import com.sysprotect.receitasmedicas.enums.SituacaoAnalise;

import jakarta.validation.constraints.NotNull;

public record AtualizarSituacaoReceitaRequestDto(
        @NotNull(message = "A situação de análise é obrigatória")
        SituacaoAnalise situacaoAnalise
) {}
