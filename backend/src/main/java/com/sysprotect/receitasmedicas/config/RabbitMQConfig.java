package com.sysprotect.receitasmedicas.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.QueueBuilder;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.JacksonJsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {

    public static final String EXCHANGE_IA = "sysprotect.ia.exchange";

    public static final String QUEUE_IA_PROCESSAMENTO = "sysprotect.ia.processamento";

    public static final String QUEUE_IA_RESPOSTA = "sysprotect.ia.resposta";
    public static final String QUEUE_OCR_PROCESSAMENTO = "sysprotect.ocr.processamento";

    public static final String ROUTING_KEY_PROCESSAMENTO = "ia.processamento";

    public static final String ROUTING_KEY_RESPOSTA = "ia.resposta";
    public static final String ROUTING_KEY_OCR_PROCESSAMENTO = "ocr.processamento";

    @Bean
    public DirectExchange iaExchange() {
        return new DirectExchange(EXCHANGE_IA);
    }

    @Bean
    public Queue iaProcessamentoQueue() {
        return QueueBuilder
                .durable(QUEUE_IA_PROCESSAMENTO)
                .build();
    }

    @Bean
    public Queue iaRespostaQueue() {
        return QueueBuilder
                .durable(QUEUE_IA_RESPOSTA)
                .build();
    }

    @Bean
    public Queue ocrProcessamentoQueue() {
        return QueueBuilder.durable(QUEUE_OCR_PROCESSAMENTO).build();
    }

    @Bean
    public Binding iaProcessamentoBinding(
            Queue iaProcessamentoQueue,
            DirectExchange iaExchange) {

        return BindingBuilder
                .bind(iaProcessamentoQueue)
                .to(iaExchange)
                .with(ROUTING_KEY_PROCESSAMENTO);
    }

    @Bean
    public Binding iaRespostaBinding(
            Queue iaRespostaQueue,
            DirectExchange iaExchange) {

        return BindingBuilder
                .bind(iaRespostaQueue)
                .to(iaExchange)
                .with(ROUTING_KEY_RESPOSTA);
    }

    @Bean
    public Binding ocrProcessamentoBinding(Queue ocrProcessamentoQueue, DirectExchange iaExchange) {
        return BindingBuilder.bind(ocrProcessamentoQueue)
                .to(iaExchange)
                .with(ROUTING_KEY_OCR_PROCESSAMENTO);
    }

    @Bean
    public MessageConverter messageConverter() {
        return new JacksonJsonMessageConverter();
    }

    @Bean
    public RabbitTemplate rabbitTemplate(
            ConnectionFactory connectionFactory,
            MessageConverter messageConverter) {

        RabbitTemplate rabbitTemplate = new RabbitTemplate(connectionFactory);

        rabbitTemplate.setMessageConverter(messageConverter);

        rabbitTemplate.setExchange(EXCHANGE_IA);

        rabbitTemplate.setRoutingKey(ROUTING_KEY_PROCESSAMENTO);

        return rabbitTemplate;
    }
}
