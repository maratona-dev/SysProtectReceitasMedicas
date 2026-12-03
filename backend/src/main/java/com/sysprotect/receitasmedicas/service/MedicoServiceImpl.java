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
import com.sysprotect.receitasmedicas.repository.ReceitaRepository;

@Service
@Transactional
public class MedicoServiceImpl implements MedicoService {

    private final MedicoRepository medicoRepository;
    private final MedicoMapper medicoMapper;
    private final ReceitaRepository receitaRepository;

    public MedicoServiceImpl(
            MedicoRepository medicoRepository,
            MedicoMapper medicoMapper,
            ReceitaRepository receitaRepository) {
        this.medicoRepository = medicoRepository;
        this.medicoMapper = medicoMapper;
        this.receitaRepository = receitaRepository;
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
            String filtroNome = "%" + nome.trim().toLowerCase() + "%";
            filtros = filtros.and((from, builder) ->
                    builder.like(builder.lower(from.get("nome")), filtroNome));
        }

        if (crm != null && !crm.isBlank()) {
            filtros = filtros.and((from, builder) ->
                    builder.equal(from.get("crm"), crm.trim()));
        }

        if (ufCrm != null && !ufCrm.isBlank()) {
            filtros = filtros.and((from, builder) ->
                    builder.equal(builder.upper(from.get("ufCrm")), ufCrm.trim().toUpperCase()));
        }

        if (crmAtivo != null) {
            filtros = filtros.and((from, builder) ->
                    builder.equal(from.get("crmAtivo"), crmAtivo));
        }

        return medicoRepository
                .findBy(filtros, query -> query.page(pageable))
                .map(medicoMapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public MedicoResponseDto findById(UUID id) {
        return medicoMapper.toResponse(findMedicoById(id));
    }

    @Override
    public MedicoResponseDto create(MedicoRequestDto dto) {
        String crm = dto.crm().trim();
        String ufCrm = dto.ufCrm().trim().toUpperCase();

        if (medicoRepository.existsByCrmAndUfCrm(crm, ufCrm)) {
            throw new RegraDeNegocioException("medico.crm.duplicado", crm, ufCrm);
        }

        Medico medico = medicoMapper.toModel(dto);
        medico.setCrm(crm);
        medico.setUfCrm(ufCrm);
        return medicoMapper.toResponse(medicoRepository.save(medico));
    }

    @Override
    public MedicoResponseDto update(UUID id, MedicoRequestDto dto) {
        Medico medico = findMedicoById(id);
        String crm = dto.crm().trim();
        String ufCrm = dto.ufCrm().trim().toUpperCase();

        if (medicoRepository.existsByCrmAndUfCrmAndIdNot(crm, ufCrm, id)) {
            throw new RegraDeNegocioException("medico.crm.duplicado", crm, ufCrm);
        }

        medicoMapper.updateModel(dto, medico);
        medico.setCrm(crm);
        medico.setUfCrm(ufCrm);
        return medicoMapper.toResponse(medicoRepository.save(medico));
    }

    @Override
    public void delete(UUID id) {
        Medico medico = findMedicoById(id);

        if (receitaRepository.existsByMedicoId(id)) {
            throw new RegraDeNegocioException("medico.possui.receitas");
        }

        medicoRepository.delete(medico);
    }

    private Medico findMedicoById(UUID id) {
        return medicoRepository.findById(id)
                .orElseThrow(() -> new RegistroNaoEncontradoException("medico.notfound", id));
    }
}
