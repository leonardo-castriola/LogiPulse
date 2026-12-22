package com.logipulse.sla.infrastructure.config;

import org.springframework.amqp.core.Queue;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {

    public static final String QUEUE_SLA_STATUS_ALTERADO = "sla.status-remessa-alterado.queue";

    @Bean
    public Queue slaStatusAlteradoQueue() {
        return new Queue(QUEUE_SLA_STATUS_ALTERADO, true);
    }

    @Bean
    public MessageConverter jsonMessageConverter() {
        return new Jackson2JsonMessageConverter();
    }
}