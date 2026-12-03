package com.sysprotect.receitasmedicas.service;

import com.sysprotect.receitasmedicas.enums.StatusProcessamentoReceita;
import com.sysprotect.receitasmedicas.dto.response.ReceitaImagemProcessamentoResponseDto;
import com.sysprotect.receitasmedicas.event.ReceitaImagemCriadaEvent;
import com.sysprotect.receitasmedicas.exception.RegistroNaoEncontradoException;
import com.sysprotect.receitasmedicas.model.ReceitaProcessamento;
import com.sysprotect.receitasmedicas.repository.ReceitaProcessamentoRepository;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ReceitaImagemProcessamentoService {

    private static final Logger log = LoggerFactory.getLogger(ReceitaImagemProcessamentoService.class);

    private final ReceitaProcessamentoRepository repository;
    private final ImagemReceitaStorageService storageService;
    private final OcrReceitaClient ocrClient;
    private final ObjectProvider<GenAiAnalysisService> genAiServiceProvider;
    private final ApplicationEventPublisher eventPublisher;

    public ReceitaImagemProcessamentoService(ReceitaProcessamentoRepository repository,
            ImagemReceitaStorageService storageService, OcrReceitaClient ocrClient,
            ObjectProvider<GenAiAnalysisService> genAiServiceProvider, ApplicationEventPublisher eventPublisher) {
        this.repository = repository;
        this.storageService = storageService;
        this.ocrClient = ocrClient;
        this.genAiServiceProvider = genAiServiceProvider;
        this.eventPublisher = eventPublisher;
    }

    public void processar(ReceitaImagemCriadaEvent evento) {
        ReceitaProcessamento processamento = repository.findByReceitaId(evento.receitaId())
                .orElseThrow(() -> new RegistroNaoEncontradoException("receita.processamento.notfound", evento.receitaId()));
        if (processamento.getStatus() == StatusProcessamentoReceita.CONCLUIDO) {
            return;
        }
        if (!processamento.getImagemObjectKey().equals(evento.imagemObjectKey())) {
            throw new IllegalArgumentException("A chave MinIO da mensagem não corresponde à receita.");
        }

        processamento.setTentativas(processamento.getTentativas() + 1);
        processamento.setErroProcessamento(null);
        try {
            processamento.setStatus(StatusProcessamentoReceita.OCR_EM_ANDAMENTO);
            repository.save(processamento);
            byte[] imagem = storageService.ler(processamento.getImagemObjectKey());
            String texto = ocrClient.extrairTexto(imagem, processamento.getImagemNomeOriginal(),
                    processamento.getImagemContentType());
            if (texto == null || texto.isBlank()) {
                throw new IllegalStateException("O OCR não conseguiu extrair texto da imagem.");
            }

            processamento.setTextoOcr(texto);
            processamento.setStatus(StatusProcessamentoReceita.IA_EM_ANDAMENTO);
            repository.save(processamento);

            GenAiAnalysisService genAiService = genAiServiceProvider.getIfAvailable();
            if (genAiService == null) {
                throw new IllegalStateException("Google GenAI está desabilitado ou sem configuração.");
            }
            processamento.setResultadoGemini(genAiService.analisarTextoReceita(texto));
            processamento.setStatus(StatusProcessamentoReceita.CONCLUIDO);
            repository.save(processamento);
        } catch (RuntimeException exception) {
            processamento.setStatus(StatusProcessamentoReceita.ERRO);
            processamento.setErroProcessamento(exception.getClass().getSimpleName());
            repository.save(processamento);
            log.error("Falha no pipeline OCR/Gemini para a receita {}.", evento.receitaId(), exception);
        }
    }

    @Transactional
    public void reprocessar(UUID receitaId) {
        ReceitaProcessamento processamento = repository.findByReceitaId(receitaId)
                .orElseThrow(() -> new RegistroNaoEncontradoException("receita.processamento.notfound", receitaId));
        if (processamento.getStatus() == StatusProcessamentoReceita.CONCLUIDO) {
            throw new IllegalStateException("A receita já foi processada com sucesso.");
        }
        processamento.setStatus(StatusProcessamentoReceita.PENDENTE);
        processamento.setErroProcessamento(null);
        repository.save(processamento);
        eventPublisher.publishEvent(new ReceitaImagemCriadaEvent(receitaId, processamento.getImagemObjectKey()));
    }

    public ReceitaImagemProcessamentoResponseDto consultar(UUID receitaId) {
        ReceitaProcessamento processamento = repository.findByReceitaId(receitaId)
                .orElseThrow(() -> new RegistroNaoEncontradoException("receita.processamento.notfound", receitaId));
        return new ReceitaImagemProcessamentoResponseDto(
                receitaId,
                processamento.getStatus(),
                processamento.getTextoOcr(),
                processamento.getResultadoGemini(),
                processamento.getTentativas(),
                processamento.getErroProcessamento(),
                processamento.getAtualizadoEm());
    }
}
