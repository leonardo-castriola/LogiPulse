package com.logipulse.sla.application.usecase;

import com.logipulse.sla.domain.event.StatusRemessaAlteradoEvent;
import com.logipulse.sla.domain.model.AlertaSla;
import com.logipulse.sla.domain.repository.AlertaSlaRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

public class ProcessarEventoSlaUseCase {

    private static final Logger log = LoggerFactory.getLogger(ProcessarEventoSlaUseCase.class);

    private final AlertaSlaRepository repository;

    public ProcessarEventoSlaUseCase(AlertaSlaRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public AlertaSla executar(StatusRemessaAlteradoEvent evento) {
        if (evento.eventId() != null) {
            Optional<AlertaSla> existente = repository.buscarPorEventId(evento.eventId());
            if (existente.isPresent()) {
                log.info("Evento duplicado ignorado por idempotência (eventId={}).", evento.eventId());
                return existente.get();
            }
        }

        AlertaSla alerta = AlertaSla.avaliar(
            evento.eventId(),
            evento.remessaId(),
            evento.codigoRastreio(),
            evento.novoStatus(),
            evento.prazoLimite(),
            evento.ocorridoEm()
        );
        return repository.salvar(alerta);
    }
}
