package com.sysprotect.receitasmedicas.service;

import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.PredicateSpecification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.sysprotect.receitasmedicas.dto.request.MedicoRequestDto;
import com.sysprotect.receitasmedicas.dto.response.MedicoResponseDto;
import com.sysprotect.receitasmedicas.exception.RegistroNaoEncontradoException;
import com.sysprotect.receitasmedicas.exception.RegraDeNegocioException;
import com.sysprotect.receitasmedicas.mapper.MedicoMapper;
import com.sysprotect.receitasmedicas.model.Medico;
import com.sysprotect.receitasmedicas.repository.MedicoRepository;

@Service
@Transactional
public class MedicoServiceImpl implements MedicoService {

    private final MedicoRepository medicoRepository;
    private final MedicoMapper medicoMapper;

    public MedicoServiceImpl(MedicoRepository medicoRepository, MedicoMapper medicoMapper) {
        this.medicoRepository = medicoRepository;
        this.medicoMapper = medicoMapper;
    }

    @Override
    @Transactional(readOnly = true)
    public Page<MedicoResponseDto> findAll(Pageable pageable) {
        return medicoRepository.findAll(pageable).map(medicoMapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<MedicoResponseDto> findAll(
            Pageable pageable, String nome, String crm, String ufCrm, Boolean crmAtivo) {
        PredicateSpecification<Medico> filtros = PredicateSpecification.unrestricted();

        if (nome != null && !nome.isBlank()) {
            String filtro = "%" + nome.trim().toLowerCase() + "%";
            filtros = filtros.and((from, builder) ->
                    builder.like(builder.lower(from.get("nome")), filtro));
        }
        if (crm != null && !crm.isBlank()) {
            String filtro = "%" + crm.trim().toLowerCase() + "%";
            filtros = filtros.and((from, builder) ->
                    builder.like(builder.lower(from.get("crm")), filtro));
        }
        if (ufCrm != null && !ufCrm.isBlank()) {
            filtros = filtros.and((from, builder) ->
                    builder.equal(from.get("ufCrm"), ufCrm.trim().toUpperCase()));
        }
        if (crmAtivo != null) {
            filtros = filtros.and((from, builder) ->
                    builder.equal(from.get("crmAtivo"), crmAtivo));
        }

        return medicoRepository.findBy(filtros, query -> query.page(pageable))
                .map(medicoMapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public MedicoResponseDto findById(UUID id) {
        return medicoMapper.toResponse(findMedicoById(id));
    }

    @Override
    public MedicoResponseDto create(MedicoRequestDto dto) {
        MedicoRequestDto normalized = normalize(dto);
        if (medicoRepository.existsByCrmAndUfCrm(normalized.crm(), normalized.ufCrm())) {
            throw new RegraDeNegocioException(
                    "medico.crm.duplicado", normalized.crm(), normalized.ufCrm());
        }
        return medicoMapper.toResponse(medicoRepository.save(medicoMapper.toModel(normalized)));
    }

    @Override
    public MedicoResponseDto update(UUID id, MedicoRequestDto dto) {
        MedicoRequestDto normalized = normalize(dto);
        Medico medico = findMedicoById(id);
        if (medicoRepository.existsByCrmAndUfCrmAndIdNot(
                normalized.crm(), normalized.ufCrm(), id)) {
            throw new RegraDeNegocioException(
                    "medico.crm.duplicado", normalized.crm(), normalized.ufCrm());
        }
        medicoMapper.updateModel(normalized, medico);
        return medicoMapper.toResponse(medicoRepository.save(medico));
    }

    @Override
    public void delete(UUID id) {
        medicoRepository.delete(findMedicoById(id));
    }

    private Medico findMedicoById(UUID id) {
        return medicoRepository.findById(id)
                .orElseThrow(() -> new RegistroNaoEncontradoException("medico.notfound", id));
    }

    private MedicoRequestDto normalize(MedicoRequestDto dto) {
        return new MedicoRequestDto(
                dto.nome().trim(),
                dto.crm().trim(),
                dto.ufCrm().trim().toUpperCase(),
                dto.especialidade() == null ? null : dto.especialidade().trim(),
                dto.crmAtivo());
    }
}
