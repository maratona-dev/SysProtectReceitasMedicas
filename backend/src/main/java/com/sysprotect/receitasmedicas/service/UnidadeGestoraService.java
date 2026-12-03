package com.sysprotect.receitasmedicas.service;

import java.util.UUID;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.sysprotect.receitasmedicas.dto.request.UnidadeGestoraRequestDto;
import com.sysprotect.receitasmedicas.dto.response.UnidadeGestoraResponseDto;
import com.sysprotect.receitasmedicas.dto.response.LookupOptionDto;

public interface UnidadeGestoraService {
    Page<UnidadeGestoraResponseDto> findAll(Pageable pageable, String codigo, String nome, Boolean ativo);

    UnidadeGestoraResponseDto findById(UUID id);

    UnidadeGestoraResponseDto create(UnidadeGestoraRequestDto request);

    UnidadeGestoraResponseDto update(UUID id, UnidadeGestoraRequestDto request);

    List<LookupOptionDto> findAvailableForUser(String username);
}
