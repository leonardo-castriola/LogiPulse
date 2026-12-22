package com.logipulse.remessas.infrastructure.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {

    public static final String EXCHANGE_REMESSAS = "logipulse.remessas.exchange";
    public static final String QUEUE_SLA_STATUS_ALTERADO = "sla.status-remessa-alterado.queue";
    public static final String ROUTING_KEY_STATUS_ALTERADO = "remessa.status.alterado";

    @Bean
    public TopicExchange remessasExchange() {
        return new TopicExchange(EXCHANGE_REMESSAS, true, false);
    }

    @Bean
    public Queue slaStatusAlteradoQueue() {
        return new Queue(QUEUE_SLA_STATUS_ALTERADO, true);
    }

    @Bean
    public Binding slaStatusAlteradoBinding(Queue slaStatusAlteradoQueue, TopicExchange remessasExchange) {
        return BindingBuilder.bind(slaStatusAlteradoQueue)
            .to(remessasExchange)
            .with(ROUTING_KEY_STATUS_ALTERADO);
    }

    @Bean
    public MessageConverter jsonMessageConverter() {
        return new Jackson2JsonMessageConverter();
    }

    @Bean
    public RabbitTemplate rabbitTemplate(ConnectionFactory connectionFactory, MessageConverter jsonMessageConverter) {
        RabbitTemplate template = new RabbitTemplate(connectionFactory);
        template.setMessageConverter(jsonMessageConverter);
        return template;
    }
}