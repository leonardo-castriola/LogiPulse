package com.logipulse.sla.domain.repository;

import com.logipulse.sla.domain.model.AlertaSla;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface AlertaSlaRepository {
    AlertaSla salvar(AlertaSla alerta);
    Optional<AlertaSla> buscarPorEventId(UUID eventId);
    List<AlertaSla> listarTodos();
}
