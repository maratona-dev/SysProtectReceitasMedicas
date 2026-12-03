package com.sysprotect.receitasmedicas.dto.request;

import java.util.UUID;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record TalaoSuspensoRequestDto(

        @NotNull(message = "A unidade gestora é obrigatória")
        UUID unidadeGestoraId,

        @NotBlank(message = "A série é obrigatória")
        @Size(max = 20, message = "A série deve ter no máximo 20 caracteres")
        String serie,

        @NotNull(message = "A numeração inicial é obrigatória")
        @Min(value = 1, message = "A numeração inicial deve ser maior que zero")
        Integer numeracaoInicial,

        @NotNull(message = "A numeração final é obrigatória")
        @Min(value = 1, message = "A numeração final deve ser maior que zero")
        Integer numeracaoFinal,

        @Size(max = 500, message = "A observação deve ter no máximo 500 caracteres")
        String observacao
) {
}