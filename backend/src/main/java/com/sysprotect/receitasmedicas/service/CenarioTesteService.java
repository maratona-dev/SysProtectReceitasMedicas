package com.sysprotect.receitasmedicas.service;

import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.sysprotect.receitasmedicas.dto.request.CenarioTesteRequestDto;
import com.sysprotect.receitasmedicas.dto.response.CenarioTesteResponseDto;

public interface CenarioTesteService {

    Page<CenarioTesteResponseDto> findAll(Pageable pageable);

    Page<CenarioTesteResponseDto> findAll(Pageable pageable, UUID condicaoTesteId, String nome, Boolean fraudeEsperada);

    CenarioTesteResponseDto findById(UUID id);

    CenarioTesteResponseDto create(CenarioTesteRequestDto dto);

    CenarioTesteResponseDto update(UUID id, CenarioTesteRequestDto dto);

    void delete(UUID id);
}
