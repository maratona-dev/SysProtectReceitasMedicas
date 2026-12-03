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
import com.sysprotect.receitasmedicas.model.CondicaoTeste;
import com.sysprotect.receitasmedicas.repository.CenarioTesteRepository;
import com.sysprotect.receitasmedicas.repository.CondicaoTesteRepository;

@Service
@Transactional
public class CenarioTesteServiceImpl implements CenarioTesteService {

    private final CenarioTesteRepository cenarioTesteRepository;
    private final CondicaoTesteRepository condicaoTesteRepository;
    private final CenarioTesteMapper cenarioTesteMapper;

    public CenarioTesteServiceImpl(
            CenarioTesteRepository cenarioTesteRepository,
            CondicaoTesteRepository condicaoTesteRepository,
            CenarioTesteMapper cenarioTesteMapper) {
        this.cenarioTesteRepository = cenarioTesteRepository;
        this.condicaoTesteRepository = condicaoTesteRepository;
        this.cenarioTesteMapper = cenarioTesteMapper;
    }

    @Override
    @Transactional(readOnly = true)
    public Page<CenarioTesteResponseDto> findAll(Pageable pageable) {
        return cenarioTesteRepository.findAll(pageable).map(cenarioTesteMapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<CenarioTesteResponseDto> findAll(
            Pageable pageable, UUID condicaoTesteId, String nome, Boolean fraudeEsperada) {
        PredicateSpecification<CenarioTeste> filtros = PredicateSpecification.unrestricted();

        if (condicaoTesteId != null) {
            filtros = filtros.and((from, builder) ->
                    builder.equal(from.get("condicaoTeste").get("id"), condicaoTesteId));
        }

        if (nome != null && !nome.isBlank()) {
            String filtroNome = "%" + nome.trim().toLowerCase() + "%";
            filtros = filtros.and((from, builder) ->
                    builder.like(builder.lower(from.get("nome")), filtroNome));
        }

        if (fraudeEsperada != null) {
            filtros = filtros.and((from, builder) ->
                    builder.equal(from.get("fraudeEsperada"), fraudeEsperada));
        }

        return cenarioTesteRepository
                .findBy(filtros, query -> query.page(pageable))
                .map(cenarioTesteMapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public CenarioTesteResponseDto findById(UUID id) {
        CenarioTeste cenario = cenarioTesteRepository.findComCondicaoById(id)
                .orElseThrow(() -> new RegistroNaoEncontradoException("cenarioTeste.notfound", id));
        return cenarioTesteMapper.toResponse(cenario);
    }

    @Override
    public CenarioTesteResponseDto create(CenarioTesteRequestDto dto) {
        CondicaoTeste condicao = findCondicaoTesteById(dto.condicaoTesteId());

        CenarioTeste cenario = cenarioTesteMapper.toModel(dto);
        cenario.setCondicaoTeste(condicao);

        return cenarioTesteMapper.toResponse(cenarioTesteRepository.save(cenario));
    }

    @Override
    public CenarioTesteResponseDto update(UUID id, CenarioTesteRequestDto dto) {
        CenarioTeste cenario = cenarioTesteRepository.findComCondicaoById(id)
                .orElseThrow(() -> new RegistroNaoEncontradoException("cenarioTeste.notfound", id));
        CondicaoTeste condicao = findCondicaoTesteById(dto.condicaoTesteId());

        cenarioTesteMapper.updateModel(dto, cenario);
        cenario.setCondicaoTeste(condicao);

        return cenarioTesteMapper.toResponse(cenarioTesteRepository.save(cenario));
    }

    @Override
    public void delete(UUID id) {
        CenarioTeste cenario = cenarioTesteRepository.findById(id)
                .orElseThrow(() -> new RegistroNaoEncontradoException("cenarioTeste.notfound", id));
        cenarioTesteRepository.delete(cenario);
    }

    private CondicaoTeste findCondicaoTesteById(UUID condicaoTesteId) {
        return condicaoTesteRepository.findById(condicaoTesteId)
                .orElseThrow(() -> new RegistroNaoEncontradoException("condicaoTeste.notfound", condicaoTesteId));
    }
}
