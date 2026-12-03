package com.sysprotect.receitasmedicas.service;

import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.PredicateSpecification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.sysprotect.receitasmedicas.dto.request.UnidadeGestoraRequestDto;
import com.sysprotect.receitasmedicas.dto.response.UnidadeGestoraResponseDto;
import com.sysprotect.receitasmedicas.exception.RegistroNaoEncontradoException;
import com.sysprotect.receitasmedicas.exception.RegraDeNegocioException;
import com.sysprotect.receitasmedicas.mapper.UnidadeGestoraMapper;
import com.sysprotect.receitasmedicas.model.UnidadeGestora;
import com.sysprotect.receitasmedicas.repository.ReceitaRepository;
import com.sysprotect.receitasmedicas.repository.TalaoAtivoRepository;
import com.sysprotect.receitasmedicas.repository.TalaoSuspensoRepository;
import com.sysprotect.receitasmedicas.repository.UnidadeGestoraRepository;

@Service
@Transactional
public class UnidadeGestoraServiceImpl implements UnidadeGestoraService {

    private final UnidadeGestoraRepository unidadeGestoraRepository;
    private final UnidadeGestoraMapper unidadeGestoraMapper;
    private final ReceitaRepository receitaRepository;
    private final TalaoAtivoRepository talaoAtivoRepository;
    private final TalaoSuspensoRepository talaoSuspensoRepository;

    public UnidadeGestoraServiceImpl(
            UnidadeGestoraRepository unidadeGestoraRepository,
            UnidadeGestoraMapper unidadeGestoraMapper,
            ReceitaRepository receitaRepository,
            TalaoAtivoRepository talaoAtivoRepository,
            TalaoSuspensoRepository talaoSuspensoRepository) {
        this.unidadeGestoraRepository = unidadeGestoraRepository;
        this.unidadeGestoraMapper = unidadeGestoraMapper;
        this.receitaRepository = receitaRepository;
        this.talaoAtivoRepository = talaoAtivoRepository;
        this.talaoSuspensoRepository = talaoSuspensoRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public Page<UnidadeGestoraResponseDto> findAll(Pageable pageable) {
        return unidadeGestoraRepository.findAll(pageable).map(unidadeGestoraMapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<UnidadeGestoraResponseDto> findAll(Pageable pageable, String codigo, String nome, Boolean ativo) {
        PredicateSpecification<UnidadeGestora> filtros = PredicateSpecification.unrestricted();

        if (codigo != null && !codigo.isBlank()) {
            String filtroCodigo = "%" + codigo.trim().toLowerCase() + "%";
            filtros = filtros.and((from, builder) ->
                    builder.like(builder.lower(from.get("codigo")), filtroCodigo));
        }

        if (nome != null && !nome.isBlank()) {
            String filtroNome = "%" + nome.trim().toLowerCase() + "%";
            filtros = filtros.and((from, builder) ->
                    builder.like(builder.lower(from.get("nome")), filtroNome));
        }

        if (ativo != null) {
            filtros = filtros.and((from, builder) ->
                    builder.equal(from.get("ativo"), ativo));
        }

        return unidadeGestoraRepository
                .findBy(filtros, query -> query.page(pageable))
                .map(unidadeGestoraMapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public UnidadeGestoraResponseDto findById(UUID id) {
        return unidadeGestoraMapper.toResponse(findUnidadeById(id));
    }

    @Override
    public UnidadeGestoraResponseDto create(UnidadeGestoraRequestDto dto) {
        String codigo = dto.codigo().trim();
        String nome = dto.nome().trim();

        if (unidadeGestoraRepository.existsByCodigo(codigo)) {
            throw new RegraDeNegocioException("unidadeGestora.codigo.duplicado", codigo);
        }
        if (unidadeGestoraRepository.existsByNome(nome)) {
            throw new RegraDeNegocioException("unidadeGestora.nome.duplicado", nome);
        }

        UnidadeGestora unidade = unidadeGestoraMapper.toModel(dto);
        unidade.setCodigo(codigo);
        unidade.setNome(nome);
        return unidadeGestoraMapper.toResponse(unidadeGestoraRepository.save(unidade));
    }

    @Override
    public UnidadeGestoraResponseDto update(UUID id, UnidadeGestoraRequestDto dto) {
        UnidadeGestora unidade = findUnidadeById(id);
        String codigo = dto.codigo().trim();
        String nome = dto.nome().trim();

        if (unidadeGestoraRepository.existsByCodigoAndIdNot(codigo, id)) {
            throw new RegraDeNegocioException("unidadeGestora.codigo.duplicado", codigo);
        }
        if (unidadeGestoraRepository.existsByNomeAndIdNot(nome, id)) {
            throw new RegraDeNegocioException("unidadeGestora.nome.duplicado", nome);
        }

        unidadeGestoraMapper.updateModel(dto, unidade);
        unidade.setCodigo(codigo);
        unidade.setNome(nome);
        return unidadeGestoraMapper.toResponse(unidadeGestoraRepository.save(unidade));
    }

    @Override
    public void delete(UUID id) {
        UnidadeGestora unidade = findUnidadeById(id);

        if (receitaRepository.existsByUnidadeGestoraId(id)
                || talaoAtivoRepository.existsByUnidadeGestoraId(id)
                || talaoSuspensoRepository.existsByUnidadeGestoraId(id)) {
            throw new RegraDeNegocioException("unidadeGestora.em.uso");
        }

        unidadeGestoraRepository.delete(unidade);
    }

    private UnidadeGestora findUnidadeById(UUID id) {
        return unidadeGestoraRepository.findById(id)
                .orElseThrow(() -> new RegistroNaoEncontradoException("unidadeGestora.notfound", id));
    }
}
