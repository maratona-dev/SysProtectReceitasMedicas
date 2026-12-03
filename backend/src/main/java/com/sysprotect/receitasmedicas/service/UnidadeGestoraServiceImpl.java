package com.sysprotect.receitasmedicas.service;

import java.util.UUID;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.PredicateSpecification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.sysprotect.receitasmedicas.dto.request.UnidadeGestoraRequestDto;
import com.sysprotect.receitasmedicas.dto.response.UnidadeGestoraResponseDto;
import com.sysprotect.receitasmedicas.dto.response.LookupOptionDto;
import com.sysprotect.receitasmedicas.exception.RegistroNaoEncontradoException;
import com.sysprotect.receitasmedicas.exception.RegraDeNegocioException;
import com.sysprotect.receitasmedicas.model.UnidadeGestora;
import com.sysprotect.receitasmedicas.repository.UnidadeGestoraRepository;
import com.sysprotect.receitasmedicas.repository.AppUserRepository;

@Service
@Transactional
public class UnidadeGestoraServiceImpl implements UnidadeGestoraService {

    private final UnidadeGestoraRepository repository;
    private final AppUserRepository userRepository;

    public UnidadeGestoraServiceImpl(
            UnidadeGestoraRepository repository, AppUserRepository userRepository) {
        this.repository = repository;
        this.userRepository = userRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public Page<UnidadeGestoraResponseDto> findAll(
            Pageable pageable, String codigo, String nome, Boolean ativo) {
        PredicateSpecification<UnidadeGestora> filtros = PredicateSpecification.unrestricted();
        if (codigo != null && !codigo.isBlank()) {
            String filtro = "%" + codigo.trim().toLowerCase() + "%";
            filtros = filtros.and((from, builder) ->
                    builder.like(builder.lower(from.get("codigo")), filtro));
        }
        if (nome != null && !nome.isBlank()) {
            String filtro = "%" + nome.trim().toLowerCase() + "%";
            filtros = filtros.and((from, builder) ->
                    builder.like(builder.lower(from.get("nome")), filtro));
        }
        if (ativo != null) {
            filtros = filtros.and((from, builder) -> builder.equal(from.get("ativo"), ativo));
        }
        return repository.findBy(filtros, query -> query.page(pageable))
                .map(this::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public UnidadeGestoraResponseDto findById(UUID id) {
        return toResponse(findUnidade(id));
    }

    @Override
    public UnidadeGestoraResponseDto create(UnidadeGestoraRequestDto request) {
        validarUnicidade(request.codigo().trim(), request.nome().trim(), null);
        UnidadeGestora unidade = new UnidadeGestora();
        aplicar(unidade, request);
        return toResponse(repository.save(unidade));
    }

    @Override
    public UnidadeGestoraResponseDto update(UUID id, UnidadeGestoraRequestDto request) {
        UnidadeGestora unidade = findUnidade(id);
        validarUnicidade(request.codigo().trim(), request.nome().trim(), id);
        aplicar(unidade, request);
        return toResponse(repository.save(unidade));
    }

    @Override
    @Transactional(readOnly = true)
    public List<LookupOptionDto> findAvailableForUser(String username) {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new RegistroNaoEncontradoException("usuario.notfound", username))
                .getUnidadesGestoras().stream()
                .filter(UnidadeGestora::getAtivo)
                .map(unidade -> new LookupOptionDto(
                        unidade.getId(), unidade.getNome(), unidade.getCodigo()))
                .toList();
    }

    private void aplicar(UnidadeGestora unidade, UnidadeGestoraRequestDto request) {
        unidade.setCodigo(request.codigo().trim());
        unidade.setNome(request.nome().trim());
        unidade.setDescricao(request.descricao());
        unidade.setAtivo(request.ativo() == null ? true : request.ativo());
    }

    private void validarUnicidade(String codigo, String nome, UUID id) {
        boolean codigoDuplicado = id == null
                ? repository.existsByCodigo(codigo)
                : repository.existsByCodigoAndIdNot(codigo, id);
        boolean nomeDuplicado = id == null
                ? repository.existsByNome(nome)
                : repository.existsByNomeAndIdNot(nome, id);
        if (codigoDuplicado) {
            throw new RegraDeNegocioException("unidadeGestora.codigo.duplicado", codigo);
        }
        if (nomeDuplicado) {
            throw new RegraDeNegocioException("unidadeGestora.nome.duplicado", nome);
        }
    }

    private UnidadeGestora findUnidade(UUID id) {
        return repository.findById(id)
                .orElseThrow(() -> new RegistroNaoEncontradoException("unidadeGestora.notfound", id));
    }

    private UnidadeGestoraResponseDto toResponse(UnidadeGestora unidade) {
        return new UnidadeGestoraResponseDto(
                unidade.getId(),
                unidade.getCodigo(),
                unidade.getNome(),
                unidade.getDescricao(),
                unidade.getAtivo());
    }
}
