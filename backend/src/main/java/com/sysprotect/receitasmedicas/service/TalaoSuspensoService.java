package com.sysprotect.receitasmedicas.service;

import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.sysprotect.receitasmedicas.dto.request.TalaoSuspensoRequestDto;
import com.sysprotect.receitasmedicas.dto.response.TalaoSuspensoResponseDto;

public interface TalaoSuspensoService {

    Page<TalaoSuspensoResponseDto> findAll(Pageable pageable);

    Page<TalaoSuspensoResponseDto> findAll(Pageable pageable, UUID unidadeGestoraId, String serie);

    TalaoSuspensoResponseDto findById(UUID id);

    TalaoSuspensoResponseDto create(TalaoSuspensoRequestDto dto);

    TalaoSuspensoResponseDto update(UUID id, TalaoSuspensoRequestDto dto);

    void delete(UUID id);
}
