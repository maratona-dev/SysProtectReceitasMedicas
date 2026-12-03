package com.sysprotect.receitasmedicas.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;

import com.sysprotect.receitasmedicas.dto.response.AppUserResponseDto;
import com.sysprotect.receitasmedicas.dto.response.RoleResponseDto;
import com.sysprotect.receitasmedicas.dto.response.UsuarioResumoResponseDto;
import com.sysprotect.receitasmedicas.model.AppUser;
import com.sysprotect.receitasmedicas.model.RoleModel;

@Mapper(
    componentModel = "spring",
    uses = {UnidadeGestoraMapper.class},
    unmappedTargetPolicy = ReportingPolicy.ERROR
)
public interface AppUserMapper {

    UsuarioResumoResponseDto toResumo(AppUser model);

    RoleResponseDto toRoleResponse(RoleModel model);

    AppUserResponseDto toResponse(AppUser model);
}
