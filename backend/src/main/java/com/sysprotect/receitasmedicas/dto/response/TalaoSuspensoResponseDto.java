package com.sysprotect.receitasmedicas.dto.response;

import java.time.LocalDateTime;
import java.util.UUID;

public record TalaoSuspensoResponseDto(

        UUID id,

        UnidadeGestoraResponseDto unidadeGestora,

        String serie,

        Integer numeracaoInicial,

        Integer numeracaoFinal,

        String observacao,

        UsuarioResumoResponseDto usuarioCadastro,

        UsuarioResumoResponseDto usuarioAlteracao,

        LocalDateTime dataCriacao,

        LocalDateTime dataAlteracao
) {
}