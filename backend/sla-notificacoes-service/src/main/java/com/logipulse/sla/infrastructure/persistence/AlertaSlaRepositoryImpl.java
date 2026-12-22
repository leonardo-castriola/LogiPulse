package com.logipulse.sla.infrastructure.persistence;

import com.logipulse.sla.domain.model.AlertaSla;
import com.logipulse.sla.domain.repository.AlertaSlaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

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
            alerta.getRemessaId(),
            alerta.getCodigoRastreio(),
            alerta.getStatusRemessa(),
            alerta.getStatusSla(),
            alerta.getMensagem(),
            alerta.getPrazoLimite(),
            alerta.getAvaliadoEm()
        );
        AlertaSlaEntity salvo = jpaRepository.save(entity);
        return new AlertaSla(
            salvo.getId(),
            salvo.getRemessaId(),
            salvo.getCodigoRastreio(),
            salvo.getStatusRemessa(),
            salvo.getStatusSla(),
            salvo.getMensagem(),
            salvo.getPrazoLimite(),
            salvo.getAvaliadoEm()
        );
    }

    @Override
    public List<AlertaSla> listarTodos() {
        return jpaRepository.findAll().stream()
            .map(e -> new AlertaSla(
                e.getId(), e.getRemessaId(), e.getCodigoRastreio(),
                e.getStatusRemessa(), e.getStatusSla(), e.getMensagem(),
                e.getPrazoLimite(), e.getAvaliadoEm()
            ))
            .toList();
    }
}