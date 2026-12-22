package com.logipulse.remessas.infrastructure.messaging;

import com.logipulse.remessas.domain.event.EventPublisher;
import com.logipulse.remessas.domain.event.StatusRemessaAlteradoEvent;
import com.logipulse.remessas.infrastructure.config.RabbitMQConfig;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

@Component
public class RabbitMQEventPublisher implements EventPublisher {

    private static final Logger log = LoggerFactory.getLogger(RabbitMQEventPublisher.class);

    private final RabbitTemplate rabbitTemplate;

    public RabbitMQEventPublisher(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    @Override
    public void publicarStatusAlterado(StatusRemessaAlteradoEvent evento) {
        rabbitTemplate.convertAndSend(
            RabbitMQConfig.EXCHANGE_REMESSAS,
            RabbitMQConfig.ROUTING_KEY_STATUS_ALTERADO,
            evento
        );
        log.info(
            "Evento StatusRemessaAlteradoEvent publicado para remessa {} ({} -> {}).",
            evento.codigoRastreio(),
            evento.statusAnterior(),
            evento.novoStatus()
        );
    }
}