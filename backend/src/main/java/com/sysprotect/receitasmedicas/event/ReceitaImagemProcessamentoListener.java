package com.sysprotect.receitasmedicas.event;

import com.sysprotect.receitasmedicas.config.RabbitMQConfig;
import com.sysprotect.receitasmedicas.service.ReceitaImagemProcessamentoService;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
public class ReceitaImagemProcessamentoListener {

    private final ReceitaImagemProcessamentoService processamentoService;

    public ReceitaImagemProcessamentoListener(ReceitaImagemProcessamentoService processamentoService) {
        this.processamentoService = processamentoService;
    }

    @RabbitListener(queues = RabbitMQConfig.QUEUE_OCR_PROCESSAMENTO)
    public void receber(ReceitaImagemCriadaEvent evento) {
        processamentoService.processar(evento);
    }
}
