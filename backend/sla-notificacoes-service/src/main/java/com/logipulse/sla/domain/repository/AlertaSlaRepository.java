package com.logipulse.sla.domain.repository;

import com.logipulse.sla.domain.model.AlertaSla;

import java.util.List;

public interface AlertaSlaRepository {
    AlertaSla salvar(AlertaSla alerta);
    List<AlertaSla> listarTodos();
}