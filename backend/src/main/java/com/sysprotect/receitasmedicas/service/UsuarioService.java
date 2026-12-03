package com.sysprotect.receitasmedicas.service;

import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.sysprotect.receitasmedicas.dto.request.UsuarioCreateRequestDto;
import com.sysprotect.receitasmedicas.dto.request.UsuarioUpdateRequestDto;
import com.sysprotect.receitasmedicas.dto.response.AppUserResponseDto;

public interface UsuarioService {
    Page<AppUserResponseDto> findAll(Pageable pageable, String username, String fullName, Boolean enabled);

    AppUserResponseDto findById(UUID id);

    AppUserResponseDto create(UsuarioCreateRequestDto request);

    AppUserResponseDto update(UUID id, UsuarioUpdateRequestDto request);
}
