package com.logipulse.sla.infrastructure.messaging;

import com.logipulse.sla.application.usecase.ProcessarEventoSlaUseCase;
import com.logipulse.sla.domain.event.StatusRemessaAlteradoEvent;
import com.logipulse.sla.domain.model.AlertaSla;
import com.logipulse.sla.infrastructure.config.RabbitMQConfig;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
public class StatusRemessaConsumer {

    private static final Logger log = LoggerFactory.getLogger(StatusRemessaConsumer.class);

    private final ProcessarEventoSlaUseCase processarEventoSlaUseCase;

    public StatusRemessaConsumer(ProcessarEventoSlaUseCase processarEventoSlaUseCase) {
        this.processarEventoSlaUseCase = processarEventoSlaUseCase;
    }

    @RabbitListener(queues = RabbitMQConfig.QUEUE_SLA_STATUS_ALTERADO)
    public void consumir(StatusRemessaAlteradoEvent evento) {
        AlertaSla alerta = processarEventoSlaUseCase.executar(evento);
        log.info(
            "Alerta SLA gerado para remessa {}: status={} | {}",
            alerta.getCodigoRastreio(),
            alerta.getStatusSla(),
            alerta.getMensagem()
        );
    }
}