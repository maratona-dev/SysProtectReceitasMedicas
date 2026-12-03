package com.sysprotect.receitasmedicas.service;

import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.PredicateSpecification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.sysprotect.receitasmedicas.dto.request.CenarioTesteRequestDto;
import com.sysprotect.receitasmedicas.dto.response.CenarioTesteResponseDto;
import com.sysprotect.receitasmedicas.exception.RegistroNaoEncontradoException;
import com.sysprotect.receitasmedicas.mapper.CenarioTesteMapper;
import com.sysprotect.receitasmedicas.model.CenarioTeste;
import com.sysprotect.receitasmedicas.repository.CenarioTesteRepository;
import com.sysprotect.receitasmedicas.repository.CondicaoTesteRepository;

@Service
@Transactional
public class CenarioTesteServiceImpl implements CenarioTesteService {
    private final CenarioTesteRepository repository;
    private final CondicaoTesteRepository condicaoRepository;
    private final CenarioTesteMapper mapper;

    public CenarioTesteServiceImpl(CenarioTesteRepository repository, CondicaoTesteRepository condicaoRepository, CenarioTesteMapper mapper) {
        this.repository = repository;
        this.condicaoRepository = condicaoRepository;
        this.mapper = mapper;
    }

    @Override @Transactional(readOnly = true)
    public Page<CenarioTesteResponseDto> findAll(Pageable pageable, UUID condicaoTesteId, String nome, Boolean fraudeEsperada) {
        PredicateSpecification<CenarioTeste> filtros = PredicateSpecification.unrestricted();
        if (condicaoTesteId != null) filtros = filtros.and((r, cb) -> cb.equal(r.get("condicaoTeste").get("id"), condicaoTesteId));
        if (nome != null && !nome.isBlank()) {
            String filtro = "%" + nome.trim().toLowerCase() + "%";
            filtros = filtros.and((r, cb) -> cb.like(cb.lower(r.get("nome")), filtro));
        }
        if (fraudeEsperada != null) filtros = filtros.and((r, cb) -> cb.equal(r.get("fraudeEsperada"), fraudeEsperada));
        return repository.findBy(filtros, q -> q.page(pageable)).map(mapper::toResponse);
    }

    @Override @Transactional(readOnly = true)
    public CenarioTesteResponseDto findById(UUID id) { return mapper.toResponse(obter(id)); }

    @Override
    public CenarioTesteResponseDto create(CenarioTesteRequestDto dto) {
        CenarioTeste cenario = mapper.toModel(dto);
        cenario.setCondicaoTeste(condicaoRepository.findById(dto.condicaoTesteId())
                .orElseThrow(() -> new RegistroNaoEncontradoException("condicaoTeste.notfound", dto.condicaoTesteId())));
        return mapper.toResponse(repository.save(cenario));
    }

    @Override
    public CenarioTesteResponseDto update(UUID id, CenarioTesteRequestDto dto) {
        CenarioTeste cenario = obter(id);
        mapper.updateModel(dto, cenario);
        cenario.setCondicaoTeste(condicaoRepository.findById(dto.condicaoTesteId())
                .orElseThrow(() -> new RegistroNaoEncontradoException("condicaoTeste.notfound", dto.condicaoTesteId())));
        return mapper.toResponse(repository.save(cenario));
    }

    @Override public void delete(UUID id) { repository.delete(obter(id)); }
    private CenarioTeste obter(UUID id) { return repository.findById(id).orElseThrow(() -> new RegistroNaoEncontradoException("cenarioTeste.notfound", id)); }
}
