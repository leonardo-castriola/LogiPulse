package com.logipulse.remessas.infrastructure.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface SpringDataRemessaRepository extends JpaRepository<RemessaEntity, UUID> {
    Optional<RemessaEntity> findByCodigoRastreio(String codigoRastreio);
    boolean existsByCodigoRastreio(String codigoRastreio);
}