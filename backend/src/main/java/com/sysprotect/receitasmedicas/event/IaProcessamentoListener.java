package com.sysprotect.receitasmedicas.event;

import com.sysprotect.receitasmedicas.config.RabbitMQConfig;
import com.sysprotect.receitasmedicas.dto.request.IaProcessamentoRequestDto;
import com.sysprotect.receitasmedicas.service.GeminiFraudAnalysisService;
import com.sysprotect.receitasmedicas.service.IaProcessamentoService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(prefix = "google.genai", name = "enabled", havingValue = "true")
public class IaProcessamentoListener {

    private static final Logger log = LoggerFactory.getLogger(IaProcessamentoListener.class);

    private final GeminiFraudAnalysisService analiseService;
    private final IaProcessamentoService processamentoService;

    public IaProcessamentoListener(
            GeminiFraudAnalysisService analiseService,
            IaProcessamentoService processamentoService) {
        this.analiseService = analiseService;
        this.processamentoService = processamentoService;
    }

    @RabbitListener(queues = RabbitMQConfig.QUEUE_IA_PROCESSAMENTO)
    public void receber(IaProcessamentoRequestDto request) {
        if (request == null || request.sguid() == null) {
            throw new IllegalArgumentException("A mensagem de processamento precisa conter sguid.");
        }

        if (!processamentoService.marcarComoProcessando(request.sguid())) {
            return;
        }

        try {
            var resultado = analiseService.analisar(request);
            processamentoService.publicarResultado(resultado);
        } catch (RuntimeException exception) {
            processamentoService.registrarFalha(
                    request.sguid(),
                    "Falha na análise da receita (" + exception.getClass().getSimpleName() + ").");
            log.error("Falha ao analisar ou responder a solicitação de IA {}.", request.sguid(), exception);
            throw exception;
        }
    }
}
