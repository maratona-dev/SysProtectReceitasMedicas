package com.sysprotect.receitasmedicas.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UnidadeGestoraRequestDto(

        @NotBlank(message = "O código da unidade gestora é obrigatório")
        @Size(max = 50)
        String codigo,

        @NotBlank(message = "O nome da unidade gestora é obrigatório")
        @Size(max = 150)
        String nome,

        @Size(max = 255)
        String descricao,

        Boolean ativo
) {
}