package com.sysprotect.receitasmedicas.event;

import static org.mockito.Mockito.verify;

import com.sysprotect.receitasmedicas.config.RabbitMQConfig;
import java.util.UUID;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.amqp.rabbit.core.RabbitTemplate;

@ExtendWith(MockitoExtension.class)
@DisplayName("Testes do ReceitaImagemCriadaEventListener")
class ReceitaImagemCriadaEventListenerTest {

    @Mock
    private RabbitTemplate rabbitTemplate;

    @Test
    @DisplayName("Publica evento de imagem na fila OCR com identificador e chave MinIO")
    void publicaEventoDeImagemNaFilaOcr() {
        // Arrange
        ReceitaImagemCriadaEventListener listener = new ReceitaImagemCriadaEventListener(rabbitTemplate);
        ReceitaImagemCriadaEvent evento = new ReceitaImagemCriadaEvent(UUID.randomUUID(), "receitas/imagem.png");

        // Act
        listener.aoCriarReceitaComImagem(evento);

        // Assert
        verify(rabbitTemplate).convertAndSend(
                RabbitMQConfig.EXCHANGE_IA,
                RabbitMQConfig.ROUTING_KEY_OCR_PROCESSAMENTO,
                evento);
    }
}
