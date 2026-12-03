package com.sysprotect.receitasmedicas.service;

import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.sysprotect.receitasmedicas.dto.request.CondicaoTesteRequestDto;
import com.sysprotect.receitasmedicas.dto.response.CondicaoTesteResponseDto;

public interface CondicaoTesteService {

    Page<CondicaoTesteResponseDto> findAll(Pageable pageable);

    Page<CondicaoTesteResponseDto> findAll(Pageable pageable, UUID tipoFraudeId, String campoAlvo, Boolean ativa);

    CondicaoTesteResponseDto findById(UUID id);

    CondicaoTesteResponseDto create(CondicaoTesteRequestDto dto);

    CondicaoTesteResponseDto update(UUID id, CondicaoTesteRequestDto dto);

    void delete(UUID id);
}
