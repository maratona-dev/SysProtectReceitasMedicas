package com.sysprotect.receitasmedicas.dto.response;

import java.util.List;

public record EnumCatalogResponseDto(
        List<EnumOptionDto> situacoesAnalise,
        List<EnumOptionDto> categoriasFraude,
        List<EnumOptionDto> statusProcessamentoReceita,
        List<EnumOptionDto> tiposReceita) {
}
