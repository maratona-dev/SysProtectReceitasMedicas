package com.sysprotect.receitasmedicas.config;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.JacksonJsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;

@DisplayName("Testes do RabbitMQConfig")
class RabbitMQConfigTest {

    private final RabbitMQConfig rabbitMQConfig = new RabbitMQConfig();

    @Test
    @DisplayName("Deve criar exchange direta")
    void deveCriarExchangeDireta() {
        // Arrange

        // Act
        DirectExchange exchange = rabbitMQConfig.iaExchange();

        // Assert
        assertThat(exchange.getName()).isEqualTo(RabbitMQConfig.EXCHANGE_IA);
        assertThat(exchange.isDurable()).isTrue();
    }

    @Test
    @DisplayName("Deve criar filas duráveis de processamento e resposta")
    void deveCriarFilasDuraveis() {
        // Arrange

        // Act
        Queue filaProcessamento = rabbitMQConfig.iaProcessamentoQueue();
        Queue filaResposta = rabbitMQConfig.iaRespostaQueue();
        Queue filaOcr = rabbitMQConfig.ocrProcessamentoQueue();

        // Assert
        assertThat(filaProcessamento.getName()).isEqualTo(RabbitMQConfig.QUEUE_IA_PROCESSAMENTO);
        assertThat(filaProcessamento.isDurable()).isTrue();
        assertThat(filaResposta.getName()).isEqualTo(RabbitMQConfig.QUEUE_IA_RESPOSTA);
        assertThat(filaResposta.isDurable()).isTrue();
        assertThat(filaOcr.getName()).isEqualTo(RabbitMQConfig.QUEUE_OCR_PROCESSAMENTO);
        assertThat(filaOcr.isDurable()).isTrue();
    }

    @Test
    @DisplayName("Deve vincular filas às routing keys corretas")
    void deveCriarBindingsCorretos() {
        // Arrange
        Queue filaProcessamento = rabbitMQConfig.iaProcessamentoQueue();
        Queue filaResposta = rabbitMQConfig.iaRespostaQueue();
        Queue filaOcr = rabbitMQConfig.ocrProcessamentoQueue();
        DirectExchange exchange = rabbitMQConfig.iaExchange();

        // Act
        Binding bindingProcessamento = rabbitMQConfig.iaProcessamentoBinding(filaProcessamento, exchange);
        Binding bindingResposta = rabbitMQConfig.iaRespostaBinding(filaResposta, exchange);
        Binding bindingOcr = rabbitMQConfig.ocrProcessamentoBinding(filaOcr, exchange);

        // Assert
        assertThat(bindingProcessamento.getDestination()).isEqualTo(filaProcessamento.getName());
        assertThat(bindingProcessamento.getRoutingKey()).isEqualTo(RabbitMQConfig.ROUTING_KEY_PROCESSAMENTO);
        assertThat(bindingResposta.getDestination()).isEqualTo(filaResposta.getName());
        assertThat(bindingResposta.getRoutingKey()).isEqualTo(RabbitMQConfig.ROUTING_KEY_RESPOSTA);
        assertThat(bindingOcr.getDestination()).isEqualTo(filaOcr.getName());
        assertThat(bindingOcr.getRoutingKey()).isEqualTo(RabbitMQConfig.ROUTING_KEY_OCR_PROCESSAMENTO);
    }

    @Test
    @DisplayName("Deve criar conversor JSON")
    void deveCriarConversorJson() {
        // Arrange

        // Act
        MessageConverter conversor = rabbitMQConfig.messageConverter();

        // Assert
        assertThat(conversor).isInstanceOf(JacksonJsonMessageConverter.class);
    }

    @Test
    @DisplayName("Deve configurar RabbitTemplate com exchange, routing key e conversor")
    void deveConfigurarRabbitTemplate() {
        // Arrange
        ConnectionFactory connectionFactory = mock(ConnectionFactory.class);
        MessageConverter conversor = rabbitMQConfig.messageConverter();

        // Act
        RabbitTemplate template = rabbitMQConfig.rabbitTemplate(connectionFactory, conversor);

        // Assert
        assertThat(template.getExchange()).isEqualTo(RabbitMQConfig.EXCHANGE_IA);
        assertThat(template.getRoutingKey()).isEqualTo(RabbitMQConfig.ROUTING_KEY_PROCESSAMENTO);
        assertThat(template.getMessageConverter()).isSameAs(conversor);
    }
}
