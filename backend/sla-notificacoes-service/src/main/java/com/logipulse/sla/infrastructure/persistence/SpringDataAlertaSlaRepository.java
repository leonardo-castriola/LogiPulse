package com.logipulse.sla.infrastructure.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface SpringDataAlertaSlaRepository extends JpaRepository<AlertaSlaEntity, UUID> {
}