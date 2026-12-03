package com.sysprotect.receitasmedicas.service;

import java.util.Arrays;

import org.springframework.stereotype.Service;

import com.sysprotect.receitasmedicas.dto.response.EnumCatalogResponseDto;
import com.sysprotect.receitasmedicas.dto.response.EnumOptionDto;
import com.sysprotect.receitasmedicas.enums.CategoriaFraude;
import com.sysprotect.receitasmedicas.enums.SituacaoAnalise;
import com.sysprotect.receitasmedicas.enums.StatusProcessamentoReceita;
import com.sysprotect.receitasmedicas.enums.TipoReceitaEnum;

@Service
public class EnumCatalogService {

    public EnumCatalogResponseDto listar() {
        return new EnumCatalogResponseDto(
                Arrays.stream(SituacaoAnalise.values())
                        .map(value -> new EnumOptionDto(value.name(), value.getNome(), value.getCodigo()))
                        .toList(),
                Arrays.stream(CategoriaFraude.values())
                        .map(value -> new EnumOptionDto(value.name(), value.getNome(), value.getCodigo()))
                        .toList(),
                Arrays.stream(StatusProcessamentoReceita.values())
                        .map(value -> new EnumOptionDto(value.name(), value.getNome(), null))
                        .toList(),
                Arrays.stream(TipoReceitaEnum.values())
                        .map(value -> new EnumOptionDto(value.name(), value.getNome(), value.getCodigo()))
                        .toList());
    }
}
