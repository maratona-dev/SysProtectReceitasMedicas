package com.sysprotect.receitasmedicas.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.ReportingPolicy;

import com.sysprotect.receitasmedicas.dto.request.TalaoSuspensoRequestDto;
import com.sysprotect.receitasmedicas.dto.response.TalaoSuspensoResponseDto;
import com.sysprotect.receitasmedicas.model.TalaoSuspenso;

@Mapper(
    componentModel = "spring",
    uses = {UnidadeGestoraMapper.class, AppUserMapper.class},
    unmappedTargetPolicy = ReportingPolicy.ERROR
)
public interface TalaoSuspensoMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "unidadeGestora", ignore = true)
    @Mapping(target = "usuarioCadastro", ignore = true)
    @Mapping(target = "usuarioAlteracao", ignore = true)
    @Mapping(target = "dataCriacao", ignore = true)
    @Mapping(target = "dataAlteracao", ignore = true)
    TalaoSuspenso toModel(TalaoSuspensoRequestDto dto);

    TalaoSuspensoResponseDto toResponse(TalaoSuspenso model);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "unidadeGestora", ignore = true)
    @Mapping(target = "usuarioCadastro", ignore = true)
    @Mapping(target = "usuarioAlteracao", ignore = true)
    @Mapping(target = "dataCriacao", ignore = true)
    @Mapping(target = "dataAlteracao", ignore = true)
    void updateModel(TalaoSuspensoRequestDto dto, @MappingTarget TalaoSuspenso model);
}
