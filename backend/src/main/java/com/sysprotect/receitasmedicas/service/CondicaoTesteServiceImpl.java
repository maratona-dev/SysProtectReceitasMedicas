package com.sysprotect.receitasmedicas.service;

import java.util.Set;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.PredicateSpecification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.sysprotect.receitasmedicas.dto.request.CondicaoTesteRequestDto;
import com.sysprotect.receitasmedicas.dto.response.CondicaoTesteResponseDto;
import com.sysprotect.receitasmedicas.exception.RegistroNaoEncontradoException;
import com.sysprotect.receitasmedicas.exception.RegraDeNegocioException;
import com.sysprotect.receitasmedicas.mapper.CondicaoTesteMapper;
import com.sysprotect.receitasmedicas.model.CondicaoTeste;
import com.sysprotect.receitasmedicas.model.TipoFraude;
import com.sysprotect.receitasmedicas.repository.CondicaoTesteRepository;
import com.sysprotect.receitasmedicas.repository.TipoFraudeRepository;

@Service
@Transactional
public class CondicaoTesteServiceImpl implements CondicaoTesteService {

    private static final Set<String> OPERADORES_PERMITIDOS = Set.of(
            "EQUALS",
            "NOT_EQUALS",
            "GREATER_THAN",
            "GREATER_THAN_OR_EQUAL",
            "LESS_THAN",
            "LESS_THAN_OR_EQUAL",
            "EXISTS",
            "CONTAINS"
    );

    private final CondicaoTesteRepository condicaoTesteRepository;
    private final TipoFraudeRepository tipoFraudeRepository;
    private final CondicaoTesteMapper condicaoTesteMapper;

    public CondicaoTesteServiceImpl(
            CondicaoTesteRepository condicaoTesteRepository,
            TipoFraudeRepository tipoFraudeRepository,
            CondicaoTesteMapper condicaoTesteMapper) {
        this.condicaoTesteRepository = condicaoTesteRepository;
        this.tipoFraudeRepository = tipoFraudeRepository;
        this.condicaoTesteMapper = condicaoTesteMapper;
    }

    @Override
    @Transactional(readOnly = true)
    public Page<CondicaoTesteResponseDto> findAll(Pageable pageable) {
        return condicaoTesteRepository.findAll(pageable).map(condicaoTesteMapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<CondicaoTesteResponseDto> findAll(
            Pageable pageable, UUID tipoFraudeId, String campoAlvo, Boolean ativa) {
        PredicateSpecification<CondicaoTeste> filtros = PredicateSpecification.unrestricted();

        if (tipoFraudeId != null) {
            filtros = filtros.and((from, builder) ->
                    builder.equal(from.get("tipoFraude").get("id"), tipoFraudeId));
        }

        if (campoAlvo != null && !campoAlvo.isBlank()) {
            String filtroCampo = "%" + campoAlvo.trim().toLowerCase() + "%";
            filtros = filtros.and((from, builder) ->
                    builder.like(builder.lower(from.get("campoAlvo")), filtroCampo));
        }

        if (ativa != null) {
            filtros = filtros.and((from, builder) ->
                    builder.equal(from.get("ativa"), ativa));
        }

        return condicaoTesteRepository
                .findBy(filtros, query -> query.page(pageable))
                .map(condicaoTesteMapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public CondicaoTesteResponseDto findById(UUID id) {
        CondicaoTeste condicao = condicaoTesteRepository.findComTipoFraudeById(id)
                .orElseThrow(() -> new RegistroNaoEncontradoException("condicaoTeste.notfound", id));
        return condicaoTesteMapper.toResponse(condicao);
    }

    @Override
    public CondicaoTesteResponseDto create(CondicaoTesteRequestDto dto) {
        TipoFraude tipoFraude = findTipoFraudeById(dto.tipoFraudeId());
        String operadorNormalizado = validarENormalizarOperador(dto.operador());

        CondicaoTeste condicao = condicaoTesteMapper.toModel(dto);
        condicao.setTipoFraude(tipoFraude);
        condicao.setOperador(operadorNormalizado);

        return condicaoTesteMapper.toResponse(condicaoTesteRepository.save(condicao));
    }

    @Override
    public CondicaoTesteResponseDto update(UUID id, CondicaoTesteRequestDto dto) {
        CondicaoTeste condicao = condicaoTesteRepository.findComTipoFraudeById(id)
                .orElseThrow(() -> new RegistroNaoEncontradoException("condicaoTeste.notfound", id));
        TipoFraude tipoFraude = findTipoFraudeById(dto.tipoFraudeId());
        String operadorNormalizado = validarENormalizarOperador(dto.operador());

        condicaoTesteMapper.updateModel(dto, condicao);
        condicao.setTipoFraude(tipoFraude);
        condicao.setOperador(operadorNormalizado);

        return condicaoTesteMapper.toResponse(condicaoTesteRepository.save(condicao));
    }

    @Override
    public void delete(UUID id) {
        CondicaoTeste condicao = condicaoTesteRepository.findById(id)
                .orElseThrow(() -> new RegistroNaoEncontradoException("condicaoTeste.notfound", id));
        condicaoTesteRepository.delete(condicao);
    }

    private TipoFraude findTipoFraudeById(UUID tipoFraudeId) {
        return tipoFraudeRepository.findById(tipoFraudeId)
                .orElseThrow(() -> new RegistroNaoEncontradoException("tipoFraude.notfound", tipoFraudeId));
    }

    private String validarENormalizarOperador(String operador) {
        String normalizado = operador.trim().toUpperCase();
        if (!OPERADORES_PERMITIDOS.contains(normalizado)) {
            throw new RegraDeNegocioException("condicaoTeste.operador.invalido", operador);
        }
        return normalizado;
    }
}
