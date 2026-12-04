package com.sysprotect.receitasmedicas.event;

import com.sysprotect.receitasmedicas.config.RabbitMQConfig;
import com.sysprotect.receitasmedicas.dto.response.IaResultadoResponseDto;
import com.sysprotect.receitasmedicas.service.IaProcessamentoService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
public class IaResultadoListener {

    private static final Logger log = LoggerFactory.getLogger(IaResultadoListener.class);

    private final IaProcessamentoService processamentoService;

    public IaResultadoListener(IaProcessamentoService processamentoService) {
        this.processamentoService = processamentoService;
    }

    @RabbitListener(queues = RabbitMQConfig.QUEUE_IA_RESPOSTA)
    public void receber(IaResultadoResponseDto resultado) {
        try {
            processamentoService.processarResultado(resultado);
        } catch (RuntimeException exception) {
            if (resultado != null && resultado.sguid() != null) {
                processamentoService.registrarFalha(
                        resultado.sguid(),
                        "Falha ao persistir a resposta da IA (" + exception.getClass().getSimpleName() + ").");
            }
            log.error("Falha ao persistir a resposta de IA {}.",
                    resultado == null ? null : resultado.sguid(), exception);
            throw exception;
        }
    }
}
