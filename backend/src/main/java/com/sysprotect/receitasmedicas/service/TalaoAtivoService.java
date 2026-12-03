package com.sysprotect.receitasmedicas.service;

import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.sysprotect.receitasmedicas.dto.request.TalaoAtivoRequestDto;
import com.sysprotect.receitasmedicas.dto.response.TalaoAtivoResponseDto;

public interface TalaoAtivoService {

    Page<TalaoAtivoResponseDto> findAll(Pageable pageable);

    Page<TalaoAtivoResponseDto> findAll(Pageable pageable, UUID unidadeGestoraId, String serie);

    TalaoAtivoResponseDto findById(UUID id);

    TalaoAtivoResponseDto create(TalaoAtivoRequestDto dto);

    TalaoAtivoResponseDto update(UUID id, TalaoAtivoRequestDto dto);

    void delete(UUID id);
}
