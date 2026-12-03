package com.sysprotect.receitasmedicas.service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.PredicateSpecification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.sysprotect.receitasmedicas.dto.request.IaProcessamentoRequestDto;
import com.sysprotect.receitasmedicas.dto.request.ReceitaItemRequestDto;
import com.sysprotect.receitasmedicas.dto.request.ReceitaRequestDto;
import com.sysprotect.receitasmedicas.dto.response.ReceitaResponseDto;
import com.sysprotect.receitasmedicas.enums.CategoriaFraude;
import com.sysprotect.receitasmedicas.enums.SituacaoAnalise;
import com.sysprotect.receitasmedicas.exception.RegistroNaoEncontradoException;
import com.sysprotect.receitasmedicas.exception.RegraDeNegocioException;
import com.sysprotect.receitasmedicas.mapper.ReceitaItemMapper;
import com.sysprotect.receitasmedicas.mapper.ReceitaMapper;
import com.sysprotect.receitasmedicas.model.Fraude;
import com.sysprotect.receitasmedicas.model.Medicamento;
import com.sysprotect.receitasmedicas.model.Medico;
import com.sysprotect.receitasmedicas.model.Paciente;
import com.sysprotect.receitasmedicas.model.Receita;
import com.sysprotect.receitasmedicas.model.ReceitaItem;
import com.sysprotect.receitasmedicas.model.UnidadeGestora;
import com.sysprotect.receitasmedicas.repository.FraudeRepository;
import com.sysprotect.receitasmedicas.repository.MedicamentoRepository;
import com.sysprotect.receitasmedicas.repository.MedicoRepository;
import com.sysprotect.receitasmedicas.repository.PacienteRepository;
import com.sysprotect.receitasmedicas.repository.ReceitaItemRepository;
import com.sysprotect.receitasmedicas.repository.ReceitaRepository;
import com.sysprotect.receitasmedicas.repository.TalaoSuspensoRepository;
import com.sysprotect.receitasmedicas.repository.TipoFraudeRepository;
import com.sysprotect.receitasmedicas.repository.UnidadeGestoraRepository;

@Service
@Transactional
public class ReceitaServiceImpl implements ReceitaService {

    private final ReceitaRepository receitaRepository;
    private final ReceitaItemRepository receitaItemRepository;
    private final FraudeRepository fraudeRepository;
    private final PacienteRepository pacienteRepository;
    private final MedicoRepository medicoRepository;
    private final MedicamentoRepository medicamentoRepository;
    private final UnidadeGestoraRepository unidadeGestoraRepository;
    private final TipoFraudeRepository tipoFraudeRepository;
    private final TalaoSuspensoRepository talaoSuspensoRepository;
    private final UsuarioAutenticadoService usuarioAutenticadoService;
    private final IaProcessamentoService iaProcessamentoService;
    private final ReceitaMapper receitaMapper;
    private final ReceitaItemMapper receitaItemMapper;

    public ReceitaServiceImpl(
            ReceitaRepository receitaRepository,
            ReceitaItemRepository receitaItemRepository,
            FraudeRepository fraudeRepository,
            PacienteRepository pacienteRepository,
            MedicoRepository medicoRepository,
            MedicamentoRepository medicamentoRepository,
            UnidadeGestoraRepository unidadeGestoraRepository,
            TipoFraudeRepository tipoFraudeRepository,
            TalaoSuspensoRepository talaoSuspensoRepository,
            UsuarioAutenticadoService usuarioAutenticadoService,
            IaProcessamentoService iaProcessamentoService,
            ReceitaMapper receitaMapper,
            ReceitaItemMapper receitaItemMapper) {
        this.receitaRepository = receitaRepository;
        this.receitaItemRepository = receitaItemRepository;
        this.fraudeRepository = fraudeRepository;
        this.pacienteRepository = pacienteRepository;
        this.medicoRepository = medicoRepository;
        this.medicamentoRepository = medicamentoRepository;
        this.unidadeGestoraRepository = unidadeGestoraRepository;
        this.tipoFraudeRepository = tipoFraudeRepository;
        this.talaoSuspensoRepository = talaoSuspensoRepository;
        this.usuarioAutenticadoService = usuarioAutenticadoService;
        this.iaProcessamentoService = iaProcessamentoService;
        this.receitaMapper = receitaMapper;
        this.receitaItemMapper = receitaItemMapper;
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ReceitaResponseDto> findAll(Pageable pageable) {
        return receitaRepository.findAll(pageable).map(receitaMapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ReceitaResponseDto> findAll(
            Pageable pageable,
            String codigoReceita,
            SituacaoAnalise situacaoAnalise,
            UUID pacienteId,
            UUID medicoId,
            UUID unidadeGestoraId) {

        PredicateSpecification<Receita> filtros = PredicateSpecification.unrestricted();

        if (codigoReceita != null && !codigoReceita.isBlank()) {
            String filtroCodigo = "%" + codigoReceita.trim().toLowerCase() + "%";
            filtros = filtros.and((from, builder) ->
                    builder.like(builder.lower(from.get("codigoReceita")), filtroCodigo));
        }

        if (situacaoAnalise != null) {
            filtros = filtros.and((from, builder) ->
                    builder.equal(from.get("situacaoAnalise"), situacaoAnalise.getCodigo()));
        }

        if (pacienteId != null) {
            filtros = filtros.and((from, builder) ->
                    builder.equal(from.get("paciente").get("id"), pacienteId));
        }

        if (medicoId != null) {
            filtros = filtros.and((from, builder) ->
                    builder.equal(from.get("medico").get("id"), medicoId));
        }

        if (unidadeGestoraId != null) {
            filtros = filtros.and((from, builder) ->
                    builder.equal(from.get("unidadeGestora").get("id"), unidadeGestoraId));
        }

        return receitaRepository
                .findBy(filtros, query -> query.page(pageable))
                .map(receitaMapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public ReceitaResponseDto findById(UUID id) {
        Receita receita = receitaRepository.findComRelacionamentosById(id)
                .orElseThrow(() -> new RegistroNaoEncontradoException("receita.notfound", id));

        receita.setItens(receitaItemRepository.findByReceitaId(id));
        receita.setFraudes(fraudeRepository.findByReceitaId(id));
        return receitaMapper.toResponse(receita);
    }

    @Override
    public ReceitaResponseDto create(ReceitaRequestDto dto) {
        String codigoReceita = dto.codigoReceita().trim();
        String hashConteudo = dto.hashConteudo().trim();

        validarUnicidadeEData(codigoReceita, hashConteudo, dto);

        UnidadeGestora unidadeGestora = validarUnidadeGestoraEAcesso(dto.unidadeGestoraId());
        Paciente paciente = pacienteRepository.findById(dto.pacienteId())
                .orElseThrow(() -> new RegistroNaoEncontradoException("paciente.notfound", dto.pacienteId()));
        Medico medico = medicoRepository.findById(dto.medicoId())
                .orElseThrow(() -> new RegistroNaoEncontradoException("medico.notfound", dto.medicoId()));

        Receita receita = receitaMapper.toModel(dto);
        receita.setCodigoReceita(codigoReceita);
        receita.setHashConteudo(hashConteudo);
        receita.setPaciente(paciente);
        receita.setMedico(medico);
        receita.setUnidadeGestora(unidadeGestora);

        for (ReceitaItemRequestDto itemDto : dto.itens()) {
            Medicamento medicamento = medicamentoRepository.findById(itemDto.medicamentoId())
                    .orElseThrow(() -> new RegistroNaoEncontradoException("medicamento.notfound", itemDto.medicamentoId()));
            ReceitaItem item = receitaItemMapper.toModel(itemDto);
            item.setMedicamento(medicamento);
            receita.adicionarItem(item);
        }

        executarValidacoesSincronas(receita);

        Receita saved = receitaRepository.save(receita);
        iaProcessamentoService.enviarParaProcessamento(montarIaRequest(saved));
        return receitaMapper.toResponse(saved);
    }

    @Override
    public ReceitaResponseDto atualizarSituacao(UUID id, SituacaoAnalise situacaoAnalise) {
        if (situacaoAnalise == null) {
            throw new RegraDeNegocioException("receita.situacao.invalida", "null");
        }

        Receita receita = receitaRepository.findComRelacionamentosById(id)
                .orElseThrow(() -> new RegistroNaoEncontradoException("receita.notfound", id));

        receita.setSituacaoAnalise(situacaoAnalise.getCodigo());
        List<Fraude> fraudes = fraudeRepository.findByReceitaId(id);

        if (situacaoAnalise == SituacaoAnalise.FALSO_POSITIVO) {
            fraudes.forEach(f -> f.setResolvida(true));
        }

        Receita updated = receitaRepository.save(receita);
        updated.setItens(receitaItemRepository.findByReceitaId(id));
        updated.setFraudes(fraudes);
        return receitaMapper.toResponse(updated);
    }

    @Override
    public void delete(UUID id) {
        Receita receita = receitaRepository.findComRelacionamentosById(id)
                .orElseThrow(() -> new RegistroNaoEncontradoException("receita.notfound", id));
        usuarioAutenticadoService.validarVinculoUnidadeGestora(receita.getUnidadeGestora().getId());
        receitaRepository.delete(receita);
    }

    private void validarUnicidadeEData(String codigoReceita, String hashConteudo, ReceitaRequestDto dto) {
        if (receitaRepository.existsByCodigoReceita(codigoReceita)) {
            throw new RegraDeNegocioException("receita.codigo.duplicado", codigoReceita);
        }
        if (receitaRepository.existsByHashConteudo(hashConteudo)) {
            throw new RegraDeNegocioException("receita.hash.duplicado");
        }
        if (dto.dataValidade().isBefore(dto.dataEmissao().toLocalDate())) {
            throw new RegraDeNegocioException(
                    "receita.validade.invalida", dto.dataValidade(), dto.dataEmissao().toLocalDate());
        }
    }

    private UnidadeGestora validarUnidadeGestoraEAcesso(UUID unidadeGestoraId) {
        UnidadeGestora unidadeGestora = unidadeGestoraRepository.findById(unidadeGestoraId)
                .orElseThrow(() -> new RegistroNaoEncontradoException("unidadeGestora.notfound", unidadeGestoraId));
        if (!Boolean.TRUE.equals(unidadeGestora.getAtivo())) {
            throw new RegraDeNegocioException("unidadeGestora.inativa", unidadeGestora.getCodigo());
        }
        usuarioAutenticadoService.validarVinculoUnidadeGestora(unidadeGestoraId);
        return unidadeGestora;
    }

    private void executarValidacoesSincronas(Receita receita) {
        boolean assinaturaValida = receita.getAssinaturaDigital() != null
                && !receita.getAssinaturaDigital().isBlank();
        boolean validadeOk = !receita.getDataValidade().isBefore(LocalDate.now());

        receita.setAssinaturaValida(assinaturaValida);
        receita.setValidadeOk(validadeOk);

        List<EvidenciaFraude> evidencias = new ArrayList<>();

        if (!assinaturaValida) {
            evidencias.add(new EvidenciaFraude(
                    CategoriaFraude.ASSINATURA_INVALIDA,
                    "Assinatura digital ausente ou em branco na submissão da receita."));
        }

        if (!validadeOk) {
            evidencias.add(new EvidenciaFraude(
                    CategoriaFraude.RECEITA_VENCIDA,
                    "Receita com data de validade expirada: " + receita.getDataValidade()));
        }

        if (!Boolean.TRUE.equals(receita.getMedico().getCrmAtivo())) {
            evidencias.add(new EvidenciaFraude(
                    CategoriaFraude.MEDICO_INVALIDO,
                    "Médico com CRM inativo: " + receita.getMedico().getCrm() + "-" + receita.getMedico().getUfCrm()));
        }

        if (!Boolean.TRUE.equals(receita.getPaciente().getAtivo())) {
            evidencias.add(new EvidenciaFraude(
                    CategoriaFraude.PACIENTE_INEXISTENTE,
                    "Paciente inativo no cadastro: " + receita.getPaciente().getCpf()));
        }

        for (ReceitaItem item : receita.getItens()) {
            Medicamento med = item.getMedicamento();
            if (!Boolean.TRUE.equals(med.getAtivo())) {
                evidencias.add(new EvidenciaFraude(
                        CategoriaFraude.MEDICAMENTO_INVALIDO,
                        "Medicamento inativo prescrito: " + med.getNome()));
            }
            if (med.getDosagemMaximaDiaria() != null
                    && item.getDosagemPrescrita().compareTo(med.getDosagemMaximaDiaria()) > 0) {
                evidencias.add(new EvidenciaFraude(
                        CategoriaFraude.DOSAGEM_INVALIDA,
                        "Dosagem prescrita (" + item.getDosagemPrescrita() + ") excede máxima diária ("
                                + med.getDosagemMaximaDiaria() + ") para " + med.getNome()));
            }
        }

        verificarTalaoSuspenso(receita, evidencias);

        for (EvidenciaFraude ev : evidencias) {
            tipoFraudeRepository.findByCodigo(ev.categoria()).ifPresent(tipoFraude -> {
                Fraude fraude = new Fraude();
                fraude.setTipoFraude(tipoFraude);
                fraude.setDataDeteccao(LocalDateTime.now());
                fraude.setDetalhesEvidencia(ev.detalhes());
                fraude.setResolvida(false);
                receita.adicionarFraude(fraude);
            });
        }

        SituacaoAnalise situacaoInicial = evidencias.isEmpty()
                ? SituacaoAnalise.NORMAL
                : SituacaoAnalise.SUSPEITA;
        receita.setSituacaoAnalise(situacaoInicial.getCodigo());
    }

    private void verificarTalaoSuspenso(Receita receita, List<EvidenciaFraude> evidencias) {
        String[] partes = receita.getCodigoReceita().split("-");
        if (partes.length != 3) {
            return;
        }
        try {
            int numero = Integer.parseInt(partes[1]);
            String serie = partes[2].trim();
            if (!serie.isEmpty() && talaoSuspensoRepository.existsNumeroEmFaixaSuspensa(
                    receita.getUnidadeGestora().getId(), serie, numero)) {
                evidencias.add(new EvidenciaFraude(
                        CategoriaFraude.TALAO_SUSPENSO,
                        "Numeração " + numero + " da série " + serie + " pertence a talão suspenso."));
            }
        } catch (NumberFormatException ignored) {
            // Formato não numérico na parcela central será avaliado assincronamente pela IA
        }
    }

    private IaProcessamentoRequestDto montarIaRequest(Receita receita) {
        List<IaProcessamentoRequestDto.MedicamentoDto> medicamentosDto = receita.getItens().stream()
                .map(item -> {
                    Medicamento med = item.getMedicamento();
                    return new IaProcessamentoRequestDto.MedicamentoDto(
                            med.getId(),
                            med.getNome(),
                            med.getCodigoAnvisa(),
                            med.getPrincipioAtivo(),
                            med.getDosagemMaximaDiaria(),
                            med.getUnidadeMedida(),
                            Boolean.TRUE.equals(med.getControlado()),
                            item.getDosagemPrescrita(),
                            item.getQuantidade(),
                            item.getPosologia()
                    );
                })
                .toList();

        return new IaProcessamentoRequestDto(
                UUID.randomUUID(),
                receita.getId(),
                receita.getCodigoReceita(),
                receita.getHashConteudo(),
                receita.getDataEmissao(),
                receita.getDataValidade(),
                receita.getAssinaturaDigital(),
                Boolean.TRUE.equals(receita.getAssinaturaValida()),
                Boolean.TRUE.equals(receita.getValidadeOk()),
                receita.getPaciente().getId(),
                receita.getPaciente().getNome(),
                receita.getPaciente().getCpf(),
                receita.getPaciente().getDataNascimento(),
                receita.getMedico().getId(),
                receita.getMedico().getNome(),
                receita.getMedico().getCrm(),
                receita.getMedico().getUfCrm(),
                receita.getMedico().getEspecialidade(),
                Boolean.TRUE.equals(receita.getMedico().getCrmAtivo()),
                receita.getUnidadeGestora().getId(),
                receita.getUnidadeGestora().getCodigo(),
                receita.getUnidadeGestora().getNome(),
                medicamentosDto
        );
    }

    private record EvidenciaFraude(CategoriaFraude categoria, String detalhes) {}
}
