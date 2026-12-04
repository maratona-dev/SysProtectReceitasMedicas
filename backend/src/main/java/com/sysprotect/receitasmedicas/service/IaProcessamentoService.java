package com.sysprotect.receitasmedicas.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.sysprotect.receitasmedicas.config.RabbitMQConfig;
import com.sysprotect.receitasmedicas.dto.request.IaProcessamentoRequestDto;
import com.sysprotect.receitasmedicas.dto.response.IaProcessamentoStatusResponseDto;
import com.sysprotect.receitasmedicas.dto.response.IaResultadoResponseDto;
import com.sysprotect.receitasmedicas.enums.SituacaoAnalise;
import com.sysprotect.receitasmedicas.enums.StatusIaProcessamento;
import com.sysprotect.receitasmedicas.enums.StatusProcessamentoReceita;
import com.sysprotect.receitasmedicas.exception.RegistroNaoEncontradoException;
import com.sysprotect.receitasmedicas.model.IaProcessamento;
import com.sysprotect.receitasmedicas.model.Receita;
import com.sysprotect.receitasmedicas.repository.AppUserRepository;
import com.sysprotect.receitasmedicas.repository.IaProcessamentoRepository;
import com.sysprotect.receitasmedicas.repository.ReceitaProcessamentoRepository;
import com.sysprotect.receitasmedicas.repository.ReceitaRepository;
import java.math.BigDecimal;
import java.util.Objects;
import java.util.UUID;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.AmqpException;
import org.springframework.amqp.core.MessageDeliveryMode;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Service
public class IaProcessamentoService {

    private static final Logger log = LoggerFactory.getLogger(IaProcessamentoService.class);

    private final RabbitTemplate rabbitTemplate;
    private final IaProcessamentoRepository iaProcessamentoRepository;
    private final ReceitaRepository receitaRepository;
    private final AppUserRepository appUserRepository;
    private final ReceitaProcessamentoRepository receitaProcessamentoRepository;
    private final ObjectMapper objectMapper;
    private final IaProcessamentoRequestFactory requestFactory;

    public IaProcessamentoService(
            RabbitTemplate rabbitTemplate,
            IaProcessamentoRepository iaProcessamentoRepository,
            ReceitaRepository receitaRepository,
            AppUserRepository appUserRepository,
            ReceitaProcessamentoRepository receitaProcessamentoRepository,
            ObjectMapper objectMapper,
            IaProcessamentoRequestFactory requestFactory) {
        this.rabbitTemplate = rabbitTemplate;
        this.iaProcessamentoRepository = iaProcessamentoRepository;
        this.receitaRepository = receitaRepository;
        this.appUserRepository = appUserRepository;
        this.receitaProcessamentoRepository = receitaProcessamentoRepository;
        this.objectMapper = objectMapper;
        this.requestFactory = requestFactory;
    }

    public UUID enviarReceitaParaProcessamento(UUID receitaId) {
        Receita receita = receitaRepository.findForIaProcessamentoById(receitaId)
                .orElseThrow(() -> new RegistroNaoEncontradoException("receita.notfound", receitaId));
        return enviarParaProcessamento(requestFactory.criar(receita));
    }

    public UUID enviarParaProcessamento(IaProcessamentoRequestDto request) {
        return enviarParaProcessamento(request, null);
    }

    public UUID enviarParaProcessamento(IaProcessamentoRequestDto request, String username) {
        if (request == null || request.receitaId() == null) {
            throw new IllegalArgumentException("A solicitação precisa conter receitaId.");
        }
        UUID sguid = request.sguid() != null
                ? request.sguid()
                : UUID.randomUUID();

        if (iaProcessamentoRepository.existsById(sguid)) {
            throw new IllegalStateException("Já existe um processamento para o identificador informado.");
        }

        Receita receita = receitaRepository.findForIaProcessamentoById(request.receitaId())
                .orElseThrow(() -> new RegistroNaoEncontradoException("receita.notfound", request.receitaId()));
        if (!Objects.equals(receita.getCodigoReceita(), request.codigoReceita())) {
            throw new IllegalArgumentException("O código da receita não corresponde ao identificador informado.");
        }
        if (username != null && !appUserRepository
                .existsByUsernameAndUnidadesGestoras_IdAndUnidadesGestoras_AtivoTrue(
                        username, receita.getUnidadeGestora().getId())) {
            throw new AccessDeniedException("Usuário não possui acesso à unidade gestora da receita.");
        }
        iaProcessamentoRepository.save(new IaProcessamento(sguid, receita));

        IaProcessamentoRequestDto mensagem = requestFactory.criar(receita).comSguid(sguid);
        try {
            rabbitTemplate.convertAndSend(
                    RabbitMQConfig.EXCHANGE_IA,
                    RabbitMQConfig.ROUTING_KEY_PROCESSAMENTO,
                    mensagem,
                    message -> {
                        message.getMessageProperties().setMessageId(sguid.toString());
                        message.getMessageProperties().setCorrelationId(sguid.toString());
                        message.getMessageProperties().setDeliveryMode(MessageDeliveryMode.PERSISTENT);
                        return message;
                    }
            );
        } catch (AmqpException exception) {
            registrarFalha(sguid, "Falha ao publicar a solicitação na fila RabbitMQ.");
            log.error("Falha ao publicar o processamento de IA {}.", sguid, exception);
            throw exception;
        }

        return sguid;
    }

    @Transactional
    public boolean marcarComoProcessando(UUID sguid) {
        IaProcessamento processamento = obterProcessamento(sguid);
        if (processamento.getStatus() == StatusIaProcessamento.CONCLUIDO) {
            return false;
        }
        processamento.setStatus(StatusIaProcessamento.PROCESSANDO);
        processamento.incrementarTentativas();
        processamento.setErroProcessamento(null);
        iaProcessamentoRepository.save(processamento);
        if (isLatest(processamento)) {
            atualizarStatusProcessamentoImagem(
                    processamento, StatusProcessamentoReceita.IA_EM_ANDAMENTO, null, null);
        }
        return true;
    }

    public void publicarResultado(IaResultadoResponseDto resultado) {
        if (resultado == null || resultado.sguid() == null) {
            throw new IllegalArgumentException("A resposta da IA precisa conter sguid.");
        }
        rabbitTemplate.convertAndSend(
                RabbitMQConfig.EXCHANGE_IA,
                RabbitMQConfig.ROUTING_KEY_RESPOSTA,
                resultado,
                message -> {
                    message.getMessageProperties().setMessageId(resultado.sguid().toString());
                    message.getMessageProperties().setCorrelationId(resultado.sguid().toString());
                    message.getMessageProperties().setDeliveryMode(MessageDeliveryMode.PERSISTENT);
                    return message;
                }
        );
    }

    @Transactional
    public void registrarFalha(UUID sguid, String mensagem) {
        IaProcessamento processamento = obterProcessamento(sguid);
        processamento.setStatus(StatusIaProcessamento.ERRO);
        processamento.setErroProcessamento(mensagem);
        iaProcessamentoRepository.save(processamento);
        if (isLatest(processamento)) {
            atualizarStatusProcessamentoImagem(processamento, StatusProcessamentoReceita.ERRO, null, mensagem);
        }
    }

    @Transactional
    public void processarResultado(IaResultadoResponseDto resultado) {
        if (resultado == null || resultado.sguid() == null || resultado.receitaId() == null) {
            throw new IllegalArgumentException("A resposta da IA precisa conter sguid e receitaId.");
        }
        IaProcessamento processamento = obterProcessamento(resultado.sguid());
        if (processamento.getStatus() == StatusIaProcessamento.CONCLUIDO) {
            return;
        }
        validarResultado(resultado);

        Receita receita = processamento.getReceita();
        if (!Objects.equals(receita.getId(), resultado.receitaId())
                || !Objects.equals(receita.getCodigoReceita(), resultado.codigoReceita())) {
            throw new IllegalArgumentException("A resposta da IA não corresponde à receita solicitada.");
        }

        IaResultadoResponseDto resultadoNormalizado = normalizarResultado(resultado);
        String resultadoJson = serializarResultado(resultadoNormalizado);
        processamento.setResultadoJson(resultadoJson);
        processamento.setErroProcessamento(null);
        processamento.setStatus(StatusIaProcessamento.CONCLUIDO);

        boolean latest = isLatest(processamento);
        if (latest) {
            SituacaoAnalise situacaoCalculada = situacaoCalculada(resultado);
            Integer situacaoAtual = receita.getSituacaoAnalise();
            if (situacaoCalculada != SituacaoAnalise.NORMAL
                    && (Objects.equals(situacaoAtual, SituacaoAnalise.NORMAL.getCodigo())
                            || (situacaoCalculada == SituacaoAnalise.FRAUDE_A_CONFIRMAR
                                    && Objects.equals(situacaoAtual, SituacaoAnalise.SUSPEITA.getCodigo())))) {
                receita.setSituacaoAnalise(situacaoCalculada.getCodigo());
                receitaRepository.save(receita);
            }
        }
        iaProcessamentoRepository.save(processamento);
        if (latest) {
            atualizarStatusProcessamentoImagem(
                    processamento, StatusProcessamentoReceita.CONCLUIDO, resultadoJson, null);
        }
    }

    @Transactional(readOnly = true)
    public IaProcessamentoStatusResponseDto consultar(UUID sguid, String username) {
        IaProcessamento processamento = obterProcessamento(sguid);
        UUID unidadeGestoraId = processamento.getReceita().getUnidadeGestora().getId();
        if (username == null || !appUserRepository
                .existsByUsernameAndUnidadesGestoras_IdAndUnidadesGestoras_AtivoTrue(username, unidadeGestoraId)) {
            throw new AccessDeniedException("Usuário não possui acesso à unidade gestora da receita.");
        }
        return montarStatus(processamento);
    }

    @Transactional(readOnly = true)
    public IaProcessamentoStatusResponseDto consultarPorReceita(UUID receitaId) {
        IaProcessamento processamento = iaProcessamentoRepository
                .findFirstByReceita_IdOrderByCriadoEmDesc(receitaId)
                .orElseThrow(() -> new RegistroNaoEncontradoException("ia.processamento.notfound", receitaId));
        return montarStatus(processamento);
    }

    private IaProcessamento obterProcessamento(UUID sguid) {
        return iaProcessamentoRepository.findById(sguid)
                .orElseThrow(() -> new RegistroNaoEncontradoException("ia.processamento.notfound", sguid));
    }

    private String serializarResultado(IaResultadoResponseDto resultado) {
        try {
            return objectMapper.writeValueAsString(resultado);
        } catch (JsonProcessingException exception) {
            throw new IllegalStateException("Não foi possível serializar o resultado da análise de IA.", exception);
        }
    }

    private void validarResultado(IaResultadoResponseDto resultado) {
        if (resultado.status() == null || resultado.status().isBlank()
                || resultado.confianca() == null
                || resultado.confianca().compareTo(BigDecimal.ZERO) < 0
                || resultado.confianca().compareTo(BigDecimal.ONE) > 0
                || resultado.fraudes() == null
                || resultado.mensagem() == null
                || resultado.mensagem().isBlank()) {
            throw new IllegalArgumentException("A resposta da IA contém campos obrigatórios inválidos.");
        }
        if ((resultado.fraude() && resultado.fraudes().isEmpty())
                || (!resultado.fraude() && !resultado.fraudes().isEmpty())) {
            throw new IllegalArgumentException(
                    "A resposta da IA possui status de fraude inconsistente com as evidências.");
        }
        resultado.fraudes().forEach(fraude -> {
            if (fraude == null
                    || fraude.codigo() == null || fraude.codigo().isBlank()
                    || fraude.descricao() == null || fraude.descricao().isBlank()
                    || fraude.evidencia() == null || fraude.evidencia().isBlank()
                    || fraude.severidade() == null
                    || fraude.severidade() < 1
                    || fraude.severidade() > 5) {
                throw new IllegalArgumentException("A resposta da IA contém evidências inválidas.");
            }
        });
    }

    private IaResultadoResponseDto normalizarResultado(IaResultadoResponseDto resultado) {
        return new IaResultadoResponseDto(
                resultado.sguid(),
                resultado.receitaId(),
                resultado.codigoReceita(),
                situacaoCalculada(resultado).name(),
                resultado.fraude(),
                resultado.confianca(),
                resultado.fraudes(),
                resultado.mensagem());
    }

    private IaResultadoResponseDto desserializarResultado(String resultadoJson) {
        if (resultadoJson == null) {
            return null;
        }
        try {
            return objectMapper.readValue(resultadoJson, IaResultadoResponseDto.class);
        } catch (JsonProcessingException exception) {
            throw new IllegalStateException("O resultado persistido da análise de IA está inválido.", exception);
        }
    }

    private IaProcessamentoStatusResponseDto montarStatus(IaProcessamento processamento) {
        return new IaProcessamentoStatusResponseDto(
                processamento.getSguid(),
                processamento.getReceita().getId(),
                processamento.getStatus(),
                desserializarResultado(processamento.getResultadoJson()),
                processamento.getErroProcessamento(),
                processamento.getTentativas(),
                processamento.getCriadoEm(),
                processamento.getAtualizadoEm()
        );
    }

    private SituacaoAnalise situacaoCalculada(IaResultadoResponseDto resultado) {
        return SituacaoAnalise.classificar(resultado.fraude(), resultado.confianca());
    }

    private boolean isLatest(IaProcessamento processamento) {
        return iaProcessamentoRepository
                .findFirstByReceita_IdOrderByCriadoEmDesc(processamento.getReceita().getId())
                .map(latest -> latest.getSguid().equals(processamento.getSguid()))
                .orElse(false);
    }

    private void atualizarStatusProcessamentoImagem(
            IaProcessamento processamento,
            StatusProcessamentoReceita status,
            String resultadoJson,
            String erro) {
        receitaProcessamentoRepository.findByReceitaId(processamento.getReceita().getId()).ifPresent(imagem -> {
            imagem.setStatus(status);
            if (resultadoJson != null) {
                imagem.setResultadoGemini(resultadoJson);
            }
            imagem.setErroProcessamento(erro);
            receitaProcessamentoRepository.save(imagem);
        });
    }
}