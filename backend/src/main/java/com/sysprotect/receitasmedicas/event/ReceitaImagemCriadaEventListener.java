package com.sysprotect.receitasmedicas.event;

import com.sysprotect.receitasmedicas.config.RabbitMQConfig;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
public class ReceitaImagemCriadaEventListener {

    private final RabbitTemplate rabbitTemplate;

    public ReceitaImagemCriadaEventListener(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void aoCriarReceitaComImagem(ReceitaImagemCriadaEvent evento) {
        rabbitTemplate.convertAndSend(
                RabbitMQConfig.EXCHANGE_IA,
                RabbitMQConfig.ROUTING_KEY_OCR_PROCESSAMENTO,
                evento);
    }
}
