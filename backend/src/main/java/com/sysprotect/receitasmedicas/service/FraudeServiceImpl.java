package com.sysprotect.receitasmedicas.service;

import java.util.List;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.PredicateSpecification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.sysprotect.receitasmedicas.dto.response.FraudeResponseDto;
import com.sysprotect.receitasmedicas.enums.CategoriaFraude;
import com.sysprotect.receitasmedicas.exception.RegistroNaoEncontradoException;
import com.sysprotect.receitasmedicas.mapper.FraudeMapper;
import com.sysprotect.receitasmedicas.model.Fraude;
import com.sysprotect.receitasmedicas.repository.FraudeRepository;

@Service
@Transactional
public class FraudeServiceImpl implements FraudeService {

    private final FraudeRepository fraudeRepository;
    private final FraudeMapper fraudeMapper;

    public FraudeServiceImpl(
            FraudeRepository fraudeRepository,
            FraudeMapper fraudeMapper) {
        this.fraudeRepository = fraudeRepository;
        this.fraudeMapper = fraudeMapper;
    }

    @Override
    @Transactional(readOnly = true)
    public Page<FraudeResponseDto> findAll(Pageable pageable) {
        return fraudeRepository.findAll(pageable).map(fraudeMapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<FraudeResponseDto> findAll(
            Pageable pageable,
            UUID receitaId,
            CategoriaFraude tipoFraude,
            Boolean resolvida) {

        PredicateSpecification<Fraude> filtros = PredicateSpecification.unrestricted();

        if (receitaId != null) {
            filtros = filtros.and((from, builder) ->
                    builder.equal(from.get("receita").get("id"), receitaId));
        }

        if (tipoFraude != null) {
            filtros = filtros.and((from, builder) ->
                    builder.equal(from.get("tipoFraude").get("codigo"), tipoFraude));
        }

        if (resolvida != null) {
            filtros = filtros.and((from, builder) ->
                    builder.equal(from.get("resolvida"), resolvida));
        }

        return fraudeRepository
                .findBy(filtros, query -> query.page(pageable))
                .map(fraudeMapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public FraudeResponseDto findById(UUID id) {
        return fraudeMapper.toResponse(findFraudeById(id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<FraudeResponseDto> findByReceitaId(UUID receitaId) {
        return fraudeRepository.findByReceitaId(receitaId).stream()
                .map(fraudeMapper::toResponse)
                .toList();
    }

    @Override
    public FraudeResponseDto atualizarResolucao(UUID id, boolean resolvida) {
        Fraude fraude = findFraudeById(id);
        fraude.setResolvida(resolvida);
        return fraudeMapper.toResponse(fraudeRepository.save(fraude));
    }

    private Fraude findFraudeById(UUID id) {
        return fraudeRepository.findComDetalhesById(id)
                .orElseThrow(() -> new RegistroNaoEncontradoException("fraude.notfound", id));
    }
}
