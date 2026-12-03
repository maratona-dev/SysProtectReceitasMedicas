package com.sysprotect.receitasmedicas.service;

import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.PredicateSpecification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.sysprotect.receitasmedicas.dto.request.MedicamentoRequestDto;
import com.sysprotect.receitasmedicas.dto.response.MedicamentoResponseDto;
import com.sysprotect.receitasmedicas.exception.RegistroNaoEncontradoException;
import com.sysprotect.receitasmedicas.exception.RegraDeNegocioException;
import com.sysprotect.receitasmedicas.mapper.MedicamentoMapper;
import com.sysprotect.receitasmedicas.model.Medicamento;
import com.sysprotect.receitasmedicas.repository.MedicamentoRepository;

@Service
@Transactional
public class MedicamentoServiceImpl implements MedicamentoService {

    private final MedicamentoRepository medicamentoRepository;
    private final MedicamentoMapper medicamentoMapper;

    public MedicamentoServiceImpl(
            MedicamentoRepository medicamentoRepository,
            MedicamentoMapper medicamentoMapper) {
        this.medicamentoRepository = medicamentoRepository;
        this.medicamentoMapper = medicamentoMapper;
    }

    @Override
    @Transactional(readOnly = true)
    public Page<MedicamentoResponseDto> findAll(Pageable pageable) {
        return medicamentoRepository.findAll(pageable).map(medicamentoMapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<MedicamentoResponseDto> findAll(
            Pageable pageable, String nome, String principioAtivo, Boolean controlado, Boolean ativo) {
        PredicateSpecification<Medicamento> filtros = PredicateSpecification.unrestricted();

        if (nome != null && !nome.isBlank()) {
            String filtro = "%" + nome.trim().toLowerCase() + "%";
            filtros = filtros.and((from, builder) ->
                    builder.like(builder.lower(from.get("nome")), filtro));
        }
        if (principioAtivo != null && !principioAtivo.isBlank()) {
            String filtro = "%" + principioAtivo.trim().toLowerCase() + "%";
            filtros = filtros.and((from, builder) ->
                    builder.like(builder.lower(from.get("principioAtivo")), filtro));
        }
        if (controlado != null) {
            filtros = filtros.and((from, builder) ->
                    builder.equal(from.get("controlado"), controlado));
        }
        if (ativo != null) {
            filtros = filtros.and((from, builder) ->
                    builder.equal(from.get("ativo"), ativo));
        }

        return medicamentoRepository.findBy(filtros, query -> query.page(pageable))
                .map(medicamentoMapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public MedicamentoResponseDto findById(UUID id) {
        return medicamentoMapper.toResponse(findMedicamentoById(id));
    }

    @Override
    public MedicamentoResponseDto create(MedicamentoRequestDto dto) {
        MedicamentoRequestDto normalized = normalize(dto);
        validarCodigoAnvisa(normalized.codigoAnvisa(), null);
        return medicamentoMapper.toResponse(
                medicamentoRepository.save(medicamentoMapper.toModel(normalized)));
    }

    @Override
    public MedicamentoResponseDto update(UUID id, MedicamentoRequestDto dto) {
        MedicamentoRequestDto normalized = normalize(dto);
        Medicamento medicamento = findMedicamentoById(id);
        validarCodigoAnvisa(normalized.codigoAnvisa(), id);
        medicamentoMapper.updateModel(normalized, medicamento);
        return medicamentoMapper.toResponse(medicamentoRepository.save(medicamento));
    }

    @Override
    public void delete(UUID id) {
        medicamentoRepository.delete(findMedicamentoById(id));
    }

    private void validarCodigoAnvisa(String codigoAnvisa, UUID id) {
        if (codigoAnvisa == null || codigoAnvisa.isBlank()) {
            return;
        }
        boolean duplicado = id == null
                ? medicamentoRepository.existsByCodigoAnvisa(codigoAnvisa)
                : medicamentoRepository.existsByCodigoAnvisaAndIdNot(codigoAnvisa, id);
        if (duplicado) {
            throw new RegraDeNegocioException("medicamento.codigo-anvisa.duplicado", codigoAnvisa);
        }
    }

    private Medicamento findMedicamentoById(UUID id) {
        return medicamentoRepository.findById(id)
                .orElseThrow(() -> new RegistroNaoEncontradoException("medicamento.notfound", id));
    }

    private MedicamentoRequestDto normalize(MedicamentoRequestDto dto) {
        return new MedicamentoRequestDto(
                dto.nome().trim(),
                dto.codigoAnvisa() == null || dto.codigoAnvisa().isBlank()
                        ? null
                        : dto.codigoAnvisa().trim(),
                dto.principioAtivo().trim(),
                dto.dosagemMaximaDiaria(),
                dto.unidadeMedida() == null ? null : dto.unidadeMedida().trim(),
                dto.controlado(),
                dto.ativo());
    }
}
