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

class RabbitMQConfigTest {

    private final RabbitMQConfig config = new RabbitMQConfig();

    @Test
    @DisplayName("deve criar exchange, filas e bindings corretamente")
    void deveCriarExchangeFilasEBindings() {
        DirectExchange exchange = config.iaExchange();
        Queue filaProcessamento = config.iaProcessamentoQueue();
        Queue filaResposta = config.iaRespostaQueue();

        Binding bindingProcessamento = config.iaProcessamentoBinding(filaProcessamento, exchange);
        Binding bindingResposta = config.iaRespostaBinding(filaResposta, exchange);

        assertThat(exchange.getName()).isEqualTo(RabbitMQConfig.EXCHANGE_IA);
        assertThat(filaProcessamento.getName()).isEqualTo(RabbitMQConfig.QUEUE_IA_PROCESSAMENTO);
        assertThat(filaProcessamento.isDurable()).isTrue();
        assertThat(filaResposta.getName()).isEqualTo(RabbitMQConfig.QUEUE_IA_RESPOSTA);
        assertThat(filaResposta.isDurable()).isTrue();
        assertThat(bindingProcessamento.getRoutingKey()).isEqualTo(RabbitMQConfig.ROUTING_KEY_PROCESSAMENTO);
        assertThat(bindingResposta.getRoutingKey()).isEqualTo(RabbitMQConfig.ROUTING_KEY_RESPOSTA);
    }

    @Test
    @DisplayName("deve criar messageConverter e rabbitTemplate configurados")
    void deveCriarMessageConverterERabbitTemplate() {
        ConnectionFactory connectionFactory = mock(ConnectionFactory.class);
        MessageConverter converter = config.messageConverter();
        RabbitTemplate template = config.rabbitTemplate(connectionFactory, converter);

        assertThat(converter).isInstanceOf(JacksonJsonMessageConverter.class);
        assertThat(template.getMessageConverter()).isSameAs(converter);
        assertThat(template.getExchange()).isEqualTo(RabbitMQConfig.EXCHANGE_IA);
        assertThat(template.getRoutingKey()).isEqualTo(RabbitMQConfig.ROUTING_KEY_PROCESSAMENTO);
    }
}
