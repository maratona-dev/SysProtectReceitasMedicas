package com.sysprotect.receitasmedicas.service;

import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import com.sysprotect.receitasmedicas.dto.request.ReceitaRequestDto;
import com.sysprotect.receitasmedicas.dto.response.ReceitaResponseDto;
import com.sysprotect.receitasmedicas.enums.SituacaoAnalise;

public interface ReceitaService {
    Page<ReceitaResponseDto> findAll(Pageable pageable, String codigoReceita, SituacaoAnalise situacaoAnalise, UUID pacienteId, UUID medicoId, UUID unidadeGestoraId);
    ReceitaResponseDto findById(UUID id);
    ReceitaResponseDto create(ReceitaRequestDto dto);
    ReceitaResponseDto createComImagem(
            ReceitaRequestDto dto, byte[] imagem, String nomeOriginal, String contentType, String username);
    ReceitaResponseDto atualizarSituacao(UUID id, SituacaoAnalise situacaoAnalise);
    void delete(UUID id);
}
