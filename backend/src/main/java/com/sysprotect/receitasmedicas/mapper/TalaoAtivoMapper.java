package com.sysprotect.receitasmedicas.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.ReportingPolicy;

import com.sysprotect.receitasmedicas.dto.request.TalaoAtivoRequestDto;
import com.sysprotect.receitasmedicas.dto.response.TalaoAtivoResponseDto;
import com.sysprotect.receitasmedicas.model.TalaoAtivo;

@Mapper(
    componentModel = "spring",
    uses = {UnidadeGestoraMapper.class, AppUserMapper.class},
    unmappedTargetPolicy = ReportingPolicy.ERROR
)
public interface TalaoAtivoMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "unidadeGestora", ignore = true)
    @Mapping(target = "usuarioCadastro", ignore = true)
    @Mapping(target = "usuarioAlteracao", ignore = true)
    @Mapping(target = "dataCriacao", ignore = true)
    @Mapping(target = "dataAlteracao", ignore = true)
    TalaoAtivo toModel(TalaoAtivoRequestDto dto);

    TalaoAtivoResponseDto toResponse(TalaoAtivo model);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "unidadeGestora", ignore = true)
    @Mapping(target = "usuarioCadastro", ignore = true)
    @Mapping(target = "usuarioAlteracao", ignore = true)
    @Mapping(target = "dataCriacao", ignore = true)
    @Mapping(target = "dataAlteracao", ignore = true)
    void updateModel(TalaoAtivoRequestDto dto, @MappingTarget TalaoAtivo model);
}
