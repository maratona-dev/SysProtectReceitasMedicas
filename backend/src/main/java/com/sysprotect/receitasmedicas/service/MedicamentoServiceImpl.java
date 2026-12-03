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
import com.sysprotect.receitasmedicas.repository.ReceitaItemRepository;

@Service
@Transactional
public class MedicamentoServiceImpl implements MedicamentoService {

    private final MedicamentoRepository medicamentoRepository;
    private final MedicamentoMapper medicamentoMapper;
    private final ReceitaItemRepository receitaItemRepository;

    public MedicamentoServiceImpl(
            MedicamentoRepository medicamentoRepository,
            MedicamentoMapper medicamentoMapper,
            ReceitaItemRepository receitaItemRepository) {
        this.medicamentoRepository = medicamentoRepository;
        this.medicamentoMapper = medicamentoMapper;
        this.receitaItemRepository = receitaItemRepository;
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
            String filtroNome = "%" + nome.trim().toLowerCase() + "%";
            filtros = filtros.and((from, builder) ->
                    builder.like(builder.lower(from.get("nome")), filtroNome));
        }

        if (principioAtivo != null && !principioAtivo.isBlank()) {
            String filtroPrincipio = "%" + principioAtivo.trim().toLowerCase() + "%";
            filtros = filtros.and((from, builder) ->
                    builder.like(builder.lower(from.get("principioAtivo")), filtroPrincipio));
        }

        if (controlado != null) {
            filtros = filtros.and((from, builder) ->
                    builder.equal(from.get("controlado"), controlado));
        }

        if (ativo != null) {
            filtros = filtros.and((from, builder) ->
                    builder.equal(from.get("ativo"), ativo));
        }

        return medicamentoRepository
                .findBy(filtros, query -> query.page(pageable))
                .map(medicamentoMapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public MedicamentoResponseDto findById(UUID id) {
        return medicamentoMapper.toResponse(findMedicamentoById(id));
    }

    @Override
    public MedicamentoResponseDto create(MedicamentoRequestDto dto) {
        String codigoAnvisa = normalizarCodigoAnvisa(dto.codigoAnvisa());

        if (codigoAnvisa != null && medicamentoRepository.existsByCodigoAnvisa(codigoAnvisa)) {
            throw new RegraDeNegocioException("medicamento.codigoAnvisa.duplicado", codigoAnvisa);
        }

        Medicamento medicamento = medicamentoMapper.toModel(dto);
        medicamento.setCodigoAnvisa(codigoAnvisa);
        return medicamentoMapper.toResponse(medicamentoRepository.save(medicamento));
    }

    @Override
    public MedicamentoResponseDto update(UUID id, MedicamentoRequestDto dto) {
        Medicamento medicamento = findMedicamentoById(id);
        String codigoAnvisa = normalizarCodigoAnvisa(dto.codigoAnvisa());

        if (codigoAnvisa != null && medicamentoRepository.existsByCodigoAnvisaAndIdNot(codigoAnvisa, id)) {
            throw new RegraDeNegocioException("medicamento.codigoAnvisa.duplicado", codigoAnvisa);
        }

        medicamentoMapper.updateModel(dto, medicamento);
        medicamento.setCodigoAnvisa(codigoAnvisa);
        return medicamentoMapper.toResponse(medicamentoRepository.save(medicamento));
    }

    @Override
    public void delete(UUID id) {
        Medicamento medicamento = findMedicamentoById(id);

        if (receitaItemRepository.existsByMedicamentoId(id)) {
            throw new RegraDeNegocioException("medicamento.possui.receitas");
        }

        medicamentoRepository.delete(medicamento);
    }

    private Medicamento findMedicamentoById(UUID id) {
        return medicamentoRepository.findById(id)
                .orElseThrow(() -> new RegistroNaoEncontradoException("medicamento.notfound", id));
    }

    private String normalizarCodigoAnvisa(String codigoAnvisa) {
        if (codigoAnvisa == null || codigoAnvisa.isBlank()) {
            return null;
        }
        return codigoAnvisa.trim();
    }
}
