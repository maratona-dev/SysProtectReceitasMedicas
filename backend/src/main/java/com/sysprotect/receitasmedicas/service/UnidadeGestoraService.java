package com.sysprotect.receitasmedicas.service;

import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.sysprotect.receitasmedicas.dto.request.UnidadeGestoraRequestDto;
import com.sysprotect.receitasmedicas.dto.response.UnidadeGestoraResponseDto;

public interface UnidadeGestoraService {

    Page<UnidadeGestoraResponseDto> findAll(Pageable pageable);

    Page<UnidadeGestoraResponseDto> findAll(Pageable pageable, String codigo, String nome, Boolean ativo);

    UnidadeGestoraResponseDto findById(UUID id);

    UnidadeGestoraResponseDto create(UnidadeGestoraRequestDto dto);

    UnidadeGestoraResponseDto update(UUID id, UnidadeGestoraRequestDto dto);

    void delete(UUID id);
}
