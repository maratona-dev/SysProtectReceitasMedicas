package com.sysprotect.receitasmedicas.service;

import java.util.List;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.sysprotect.receitasmedicas.dto.response.FraudeResponseDto;
import com.sysprotect.receitasmedicas.enums.CategoriaFraude;

public interface FraudeService {

    Page<FraudeResponseDto> findAll(Pageable pageable);

    Page<FraudeResponseDto> findAll(
            Pageable pageable,
            UUID receitaId,
            CategoriaFraude tipoFraude,
            Boolean resolvida);

    FraudeResponseDto findById(UUID id);

    List<FraudeResponseDto> findByReceitaId(UUID receitaId);

    FraudeResponseDto atualizarResolucao(UUID id, boolean resolvida);
}
