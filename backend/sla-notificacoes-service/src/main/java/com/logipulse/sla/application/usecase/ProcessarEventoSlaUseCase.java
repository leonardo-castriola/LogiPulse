package com.logipulse.sla.application.usecase;

import com.logipulse.sla.domain.event.StatusRemessaAlteradoEvent;
import com.logipulse.sla.domain.model.AlertaSla;
import com.logipulse.sla.domain.repository.AlertaSlaRepository;

public class ProcessarEventoSlaUseCase {

    private final AlertaSlaRepository repository;

    public ProcessarEventoSlaUseCase(AlertaSlaRepository repository) {
        this.repository = repository;
    }

    public AlertaSla executar(StatusRemessaAlteradoEvent evento) {
        AlertaSla alerta = AlertaSla.avaliar(
            evento.remessaId(),
            evento.codigoRastreio(),
            evento.novoStatus(),
            evento.prazoLimite(),
            evento.ocorridoEm()
        );
        return repository.salvar(alerta);
    }
}