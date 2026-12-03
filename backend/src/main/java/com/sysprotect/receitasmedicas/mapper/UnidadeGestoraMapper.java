package com.sysprotect.receitasmedicas.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.ReportingPolicy;

import com.sysprotect.receitasmedicas.dto.request.UnidadeGestoraRequestDto;
import com.sysprotect.receitasmedicas.dto.response.UnidadeGestoraResponseDto;
import com.sysprotect.receitasmedicas.model.UnidadeGestora;

@Mapper(
    componentModel = "spring",
    unmappedTargetPolicy = ReportingPolicy.ERROR
)
public interface UnidadeGestoraMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "ativo", defaultValue = "true")
    UnidadeGestora toModel(UnidadeGestoraRequestDto dto);

    UnidadeGestoraResponseDto toResponse(UnidadeGestora model);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "ativo", defaultValue = "true")
    void updateModel(UnidadeGestoraRequestDto dto, @MappingTarget UnidadeGestora model);
}
