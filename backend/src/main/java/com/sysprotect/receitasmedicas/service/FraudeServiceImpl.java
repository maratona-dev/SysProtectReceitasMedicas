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
    private final FraudeRepository repository;
    private final FraudeMapper mapper;

    public FraudeServiceImpl(FraudeRepository repository, FraudeMapper mapper) { this.repository = repository; this.mapper = mapper; }

    @Override @Transactional(readOnly = true)
    public Page<FraudeResponseDto> findAll(Pageable pageable, UUID receitaId, CategoriaFraude tipoFraude, Boolean resolvida) {
        PredicateSpecification<Fraude> filtros = PredicateSpecification.unrestricted();
        if (receitaId != null) filtros = filtros.and((r, cb) -> cb.equal(r.get("receita").get("id"), receitaId));
        if (tipoFraude != null) filtros = filtros.and((r, cb) -> cb.equal(r.get("tipoFraude").get("codigo"), tipoFraude));
        if (resolvida != null) filtros = filtros.and((r, cb) -> cb.equal(r.get("resolvida"), resolvida));
        return repository.findBy(filtros, q -> q.page(pageable)).map(mapper::toResponse);
    }

    @Override @Transactional(readOnly = true)
    public FraudeResponseDto findById(UUID id) { return mapper.toResponse(obter(id)); }

    @Override @Transactional(readOnly = true)
    public List<FraudeResponseDto> findByReceitaId(UUID receitaId) {
        return repository.findByReceitaIdOrderByDataDeteccaoAsc(receitaId)
                .stream().map(mapper::toResponse).toList();
    }

    @Override public FraudeResponseDto atualizarResolucao(UUID id, boolean resolvida) {
        Fraude fraude = obter(id);
        fraude.setResolvida(resolvida);
        return mapper.toResponse(repository.save(fraude));
    }

    private Fraude obter(UUID id) { return repository.findById(id).orElseThrow(() -> new RegistroNaoEncontradoException("fraude.notfound", id)); }
}
