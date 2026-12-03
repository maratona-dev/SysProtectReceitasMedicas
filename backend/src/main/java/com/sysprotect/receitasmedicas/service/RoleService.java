package com.sysprotect.receitasmedicas.service;

import java.util.List;

import com.sysprotect.receitasmedicas.dto.response.RoleResponseDto;

public interface RoleService {
    List<RoleResponseDto> findAll();
}
