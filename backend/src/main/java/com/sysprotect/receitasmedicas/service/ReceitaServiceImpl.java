package com.sysprotect.receitasmedicas.service;

import java.util.ArrayList;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.PredicateSpecification;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.security.access.AccessDeniedException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import com.sysprotect.receitasmedicas.dto.request.ReceitaItemRequestDto;
import com.sysprotect.receitasmedicas.dto.request.IaProcessamentoRequestDto;
import com.sysprotect.receitasmedicas.dto.request.ReceitaRequestDto;
import com.sysprotect.receitasmedicas.dto.response.ReceitaResponseDto;
import com.sysprotect.receitasmedicas.enums.SituacaoAnalise;
import com.sysprotect.receitasmedicas.enums.StatusProcessamentoReceita;
import com.sysprotect.receitasmedicas.event.ReceitaImagemCriadaEvent;
import com.sysprotect.receitasmedicas.exception.RegistroNaoEncontradoException;
import com.sysprotect.receitasmedicas.exception.RegraDeNegocioException;
import com.sysprotect.receitasmedicas.mapper.ReceitaItemMapper;
import com.sysprotect.receitasmedicas.mapper.ReceitaMapper;
import com.sysprotect.receitasmedicas.model.*;
import com.sysprotect.receitasmedicas.repository.*;

@Service
@Transactional
public class ReceitaServiceImpl implements ReceitaService {
    private static final Logger log = LoggerFactory.getLogger(ReceitaServiceImpl.class);
    private final ReceitaRepository repository;
    private final PacienteRepository pacienteRepository;
    private final MedicoRepository medicoRepository;
    private final MedicamentoRepository medicamentoRepository;
    private final UnidadeGestoraRepository unidadeRepository;
    private final AppUserRepository appUserRepository;
    private final ReceitaMapper mapper;
    private final ReceitaItemMapper itemMapper;
    private final ApplicationEventPublisher eventPublisher;
    private final ImagemReceitaStorageService imagemStorageService;

    public ReceitaServiceImpl(ReceitaRepository repository, PacienteRepository pacienteRepository,
            MedicoRepository medicoRepository, MedicamentoRepository medicamentoRepository,
            UnidadeGestoraRepository unidadeRepository, AppUserRepository appUserRepository,
            ReceitaMapper mapper, ReceitaItemMapper itemMapper,
            ApplicationEventPublisher eventPublisher, ImagemReceitaStorageService imagemStorageService) {
        this.repository = repository; this.pacienteRepository = pacienteRepository; this.medicoRepository = medicoRepository;
        this.medicamentoRepository = medicamentoRepository; this.unidadeRepository = unidadeRepository;
        this.appUserRepository = appUserRepository;
        this.mapper = mapper; this.itemMapper = itemMapper;
        this.eventPublisher = eventPublisher;
        this.imagemStorageService = imagemStorageService;
    }

    @Override @Transactional(readOnly = true)
    public Page<ReceitaResponseDto> findAll(Pageable pageable, String codigoReceita, SituacaoAnalise situacaoAnalise,
            UUID pacienteId, UUID medicoId, UUID unidadeGestoraId) {
        PredicateSpecification<Receita> f = PredicateSpecification.unrestricted();
        if (codigoReceita != null && !codigoReceita.isBlank()) {
            String codigo = "%" + codigoReceita.trim().toLowerCase() + "%";
            f = f.and((r, cb) -> cb.like(cb.lower(r.get("codigoReceita")), codigo));
        }
        if (situacaoAnalise != null) f = f.and((r, cb) -> cb.equal(r.get("situacaoAnalise"), situacaoAnalise.getCodigo()));
        if (pacienteId != null) f = f.and((r, cb) -> cb.equal(r.get("paciente").get("id"), pacienteId));
        if (medicoId != null) f = f.and((r, cb) -> cb.equal(r.get("medico").get("id"), medicoId));
        if (unidadeGestoraId != null) f = f.and((r, cb) -> cb.equal(r.get("unidadeGestora").get("id"), unidadeGestoraId));
        return repository.findBy(f, q -> q.page(pageable)).map(mapper::toResponse);
    }

    @Override @Transactional(readOnly = true)
    public ReceitaResponseDto findById(UUID id) { return mapper.toResponse(obter(id)); }

    @Override
    public ReceitaResponseDto create(ReceitaRequestDto dto) {
        return criar(dto, null);
    }

    @Override
    public ReceitaResponseDto createComImagem(ReceitaRequestDto dto, byte[] imagem, String nomeOriginal,
            String contentType, String username) {
        if (!appUserRepository.existsByUsernameAndUnidadesGestoras_IdAndUnidadesGestoras_AtivoTrue(
                username, dto.unidadeGestoraId())) {
            throw new AccessDeniedException("Usuário não possui acesso à unidade gestora informada.");
        }
        validarDuplicidade(dto);
        String objectKey = imagemStorageService.armazenar(imagem, contentType);
        boolean cleanupAfterRollback = agendarCompensacaoDoUpload(objectKey);
        try {
            ReceitaProcessamento processamento = new ReceitaProcessamento();
            processamento.setImagemObjectKey(objectKey);
            processamento.setImagemNomeOriginal(sanitizarNome(nomeOriginal));
            processamento.setImagemContentType(contentType);
            processamento.setStatus(StatusProcessamentoReceita.PENDENTE);
            return criar(dto, processamento);
        } catch (RuntimeException exception) {
            if (!cleanupAfterRollback) {
                removerImagemComLog(objectKey, exception);
            }
            throw exception;
        }
    }

    private boolean agendarCompensacaoDoUpload(String objectKey) {
        if (!TransactionSynchronizationManager.isSynchronizationActive()) {
            return false;
        }
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCompletion(int status) {
                if (status == STATUS_ROLLED_BACK) {
                    removerImagemComLog(objectKey, null);
                }
            }
        });
        return true;
    }

    private void removerImagemComLog(String objectKey, RuntimeException erroOriginal) {
        try {
            imagemStorageService.remover(objectKey);
        } catch (RuntimeException falhaAoRemover) {
            if (erroOriginal != null) {
                erroOriginal.addSuppressed(falhaAoRemover);
            }
            log.error("Falha ao compensar upload MinIO após erro ao cadastrar receita.", falhaAoRemover);
        }
    }

    private ReceitaResponseDto criar(ReceitaRequestDto dto, ReceitaProcessamento processamento) {
        validarDuplicidade(dto);
        Receita receita = mapper.toModel(dto);
        receita.setPaciente(pacienteRepository.findById(dto.pacienteId()).orElseThrow(() -> new RegistroNaoEncontradoException("paciente.notfound", dto.pacienteId())));
        receita.setMedico(medicoRepository.findById(dto.medicoId()).orElseThrow(() -> new RegistroNaoEncontradoException("medico.notfound", dto.medicoId())));
        receita.setUnidadeGestora(unidadeRepository.findById(dto.unidadeGestoraId()).orElseThrow(() -> new RegistroNaoEncontradoException("unidadeGestora.notfound", dto.unidadeGestoraId())));
        receita.setSituacaoAnalise(SituacaoAnalise.NORMAL.getCodigo());
        receita.setAssinaturaValida(false);
        receita.setValidadeOk(!dto.dataValidade().isBefore(java.time.LocalDate.now()));
        receita.setItens(new ArrayList<>());
        for (ReceitaItemRequestDto itemDto : dto.itens()) {
            Medicamento medicamento = medicamentoRepository.findById(itemDto.medicamentoId())
                    .orElseThrow(() -> new RegistroNaoEncontradoException("medicamento.notfound", itemDto.medicamentoId()));
            ReceitaItem item = itemMapper.toModel(itemDto);
            item.setMedicamento(medicamento);
            receita.adicionarItem(item);
        }
        if (processamento != null) receita.setProcessamento(processamento);
        Receita salva = repository.save(receita);
        if (processamento == null) {
            eventPublisher.publishEvent(criarMensagemProcessamento(salva));
        } else {
            eventPublisher.publishEvent(new ReceitaImagemCriadaEvent(salva.getId(), processamento.getImagemObjectKey()));
        }
        return mapper.toResponse(salva);
    }

    private void validarDuplicidade(ReceitaRequestDto dto) {
        if (repository.existsByCodigoReceita(dto.codigoReceita())) throw new RegraDeNegocioException("receita.codigo.duplicado", dto.codigoReceita());
        if (repository.existsByHashConteudo(dto.hashConteudo())) throw new RegraDeNegocioException("receita.hash.duplicado", dto.hashConteudo());
    }

    private String sanitizarNome(String nome) {
        if (nome == null || nome.isBlank()) return "imagem";
        String nomeBase = nome.replace('\\', '/');
        nomeBase = nomeBase.substring(nomeBase.lastIndexOf('/') + 1);
        String seguro = nomeBase.replaceAll("[\\p{Cntrl}]", "").trim();
        return seguro.length() > 255 ? seguro.substring(0, 255) : seguro;
    }

    @Override
    public ReceitaResponseDto atualizarSituacao(UUID id, SituacaoAnalise situacaoAnalise) {
        Receita receita = obter(id);
        receita.setSituacaoAnalise(situacaoAnalise.getCodigo());
        return mapper.toResponse(repository.save(receita));
    }

    @Override public void delete(UUID id) { repository.delete(obter(id)); }

    private Receita obter(UUID id) { return repository.findById(id).orElseThrow(() -> new RegistroNaoEncontradoException("receita.notfound", id)); }

    private IaProcessamentoRequestDto criarMensagemProcessamento(Receita receita) {
        Paciente paciente = receita.getPaciente();
        Medico medico = receita.getMedico();
        UnidadeGestora unidade = receita.getUnidadeGestora();
        var medicamentos = receita.getItens().stream().map(item -> {
            Medicamento med = item.getMedicamento();
            return new IaProcessamentoRequestDto.MedicamentoDto(med.getId(), med.getNome(), med.getCodigoAnvisa(),
                    med.getPrincipioAtivo(), med.getDosagemMaximaDiaria(), med.getUnidadeMedida(),
                    Boolean.TRUE.equals(med.getControlado()), item.getDosagemPrescrita(), item.getQuantidade(), item.getPosologia());
        }).toList();
        return new IaProcessamentoRequestDto(null, receita.getId(), receita.getCodigoReceita(), receita.getHashConteudo(),
                receita.getDataEmissao(), receita.getDataValidade(), receita.getAssinaturaDigital(),
                Boolean.TRUE.equals(receita.getAssinaturaValida()), Boolean.TRUE.equals(receita.getValidadeOk()),
                paciente.getId(), paciente.getNome(), paciente.getCpf(), paciente.getDataNascimento(),
                medico.getId(), medico.getNome(), medico.getCrm(), medico.getUfCrm(), medico.getEspecialidade(),
                Boolean.TRUE.equals(medico.getCrmAtivo()), unidade.getId(), unidade.getCodigo(), unidade.getNome(), medicamentos);
    }
}
