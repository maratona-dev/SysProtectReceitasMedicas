package com.sysprotect.receitasmedicas.service;

import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.PredicateSpecification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.sysprotect.receitasmedicas.dto.request.CondicaoTesteRequestDto;
import com.sysprotect.receitasmedicas.dto.response.CondicaoTesteResponseDto;
import com.sysprotect.receitasmedicas.exception.RegistroNaoEncontradoException;
import com.sysprotect.receitasmedicas.mapper.CondicaoTesteMapper;
import com.sysprotect.receitasmedicas.model.CondicaoTeste;
import com.sysprotect.receitasmedicas.repository.CondicaoTesteRepository;
import com.sysprotect.receitasmedicas.repository.TipoFraudeRepository;

@Service
@Transactional
public class CondicaoTesteServiceImpl implements CondicaoTesteService {
    private final CondicaoTesteRepository repository;
    private final TipoFraudeRepository tipoFraudeRepository;
    private final CondicaoTesteMapper mapper;

    public CondicaoTesteServiceImpl(CondicaoTesteRepository repository, TipoFraudeRepository tipoFraudeRepository, CondicaoTesteMapper mapper) {
        this.repository = repository;
        this.tipoFraudeRepository = tipoFraudeRepository;
        this.mapper = mapper;
    }

    @Override @Transactional(readOnly = true)
    public Page<CondicaoTesteResponseDto> findAll(Pageable pageable, UUID tipoFraudeId, String campoAlvo, Boolean ativa) {
        PredicateSpecification<CondicaoTeste> filtros = PredicateSpecification.unrestricted();
        if (tipoFraudeId != null) filtros = filtros.and((r, cb) -> cb.equal(r.get("tipoFraude").get("id"), tipoFraudeId));
        if (campoAlvo != null && !campoAlvo.isBlank()) {
            String filtro = "%" + campoAlvo.trim().toLowerCase() + "%";
            filtros = filtros.and((r, cb) -> cb.like(cb.lower(r.get("campoAlvo")), filtro));
        }
        if (ativa != null) filtros = filtros.and((r, cb) -> cb.equal(r.get("ativa"), ativa));
        return repository.findBy(filtros, q -> q.page(pageable)).map(mapper::toResponse);
    }

    @Override @Transactional(readOnly = true)
    public CondicaoTesteResponseDto findById(UUID id) { return mapper.toResponse(obter(id)); }

    @Override public CondicaoTesteResponseDto create(CondicaoTesteRequestDto dto) {
        CondicaoTeste condicao = mapper.toModel(dto);
        condicao.setTipoFraude(tipoFraudeRepository.findById(dto.tipoFraudeId())
                .orElseThrow(() -> new RegistroNaoEncontradoException("tipoFraude.notfound", dto.tipoFraudeId())));
        return mapper.toResponse(repository.save(condicao));
    }

    @Override public CondicaoTesteResponseDto update(UUID id, CondicaoTesteRequestDto dto) {
        CondicaoTeste condicao = obter(id);
        mapper.updateModel(dto, condicao);
        condicao.setTipoFraude(tipoFraudeRepository.findById(dto.tipoFraudeId())
                .orElseThrow(() -> new RegistroNaoEncontradoException("tipoFraude.notfound", dto.tipoFraudeId())));
        return mapper.toResponse(repository.save(condicao));
    }

    @Override public void delete(UUID id) { repository.delete(obter(id)); }
    private CondicaoTeste obter(UUID id) { return repository.findById(id).orElseThrow(() -> new RegistroNaoEncontradoException("condicaoTeste.notfound", id)); }
}
