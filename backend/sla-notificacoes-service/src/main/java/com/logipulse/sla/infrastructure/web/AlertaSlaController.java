package com.logipulse.sla.infrastructure.web;

import com.logipulse.sla.domain.model.AlertaSla;
import com.logipulse.sla.domain.repository.AlertaSlaRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/alertas-sla")
public class AlertaSlaController {

    private final AlertaSlaRepository repository;

    public AlertaSlaController(AlertaSlaRepository repository) {
        this.repository = repository;
    }

    @GetMapping
    public ResponseEntity<List<AlertaSla>> listar() {
        return ResponseEntity.ok(repository.listarTodos());
    }
}