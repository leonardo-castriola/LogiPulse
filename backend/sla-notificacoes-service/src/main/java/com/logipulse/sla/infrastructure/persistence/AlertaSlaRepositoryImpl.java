package com.logipulse.sla.infrastructure.persistence;

import com.logipulse.sla.domain.model.AlertaSla;
import com.logipulse.sla.domain.repository.AlertaSlaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public class AlertaSlaRepositoryImpl implements AlertaSlaRepository {

    private final SpringDataAlertaSlaRepository jpaRepository;

    public AlertaSlaRepositoryImpl(SpringDataAlertaSlaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public AlertaSla salvar(AlertaSla alerta) {
        AlertaSlaEntity entity = new AlertaSlaEntity(
            alerta.getId(),
            alerta.getEventId(),
            alerta.getRemessaId(),
            alerta.getCodigoRastreio(),
            alerta.getStatusRemessa(),
            alerta.getStatusSla(),
            alerta.getMensagem(),
            alerta.getPrazoLimite(),
            alerta.getAvaliadoEm()
        );
        return toDomain(jpaRepository.save(entity));
    }

    @Override
    public Optional<AlertaSla> buscarPorEventId(UUID eventId) {
        return jpaRepository.findByEventId(eventId).map(this::toDomain);
    }

    @Override
    public List<AlertaSla> listarTodos() {
        return jpaRepository.findAll().stream()
            .map(this::toDomain)
            .toList();
    }

    private AlertaSla toDomain(AlertaSlaEntity e) {
        return new AlertaSla(
            e.getId(), e.getEventId(), e.getRemessaId(), e.getCodigoRastreio(),
            e.getStatusRemessa(), e.getStatusSla(), e.getMensagem(),
            e.getPrazoLimite(), e.getAvaliadoEm()
        );
    }
}
