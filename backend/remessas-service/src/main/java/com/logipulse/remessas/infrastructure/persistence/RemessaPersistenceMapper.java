package com.logipulse.remessas.infrastructure.persistence;

import com.logipulse.remessas.domain.model.Remessa;
import com.logipulse.remessas.domain.valueobject.CodigoRastreio;

public final class RemessaPersistenceMapper {

    private RemessaPersistenceMapper() {}

    public static RemessaEntity toEntity(Remessa domain) {
        return new RemessaEntity(
            domain.getId(),
            domain.getCodigoRastreio().valor(),
            domain.getOrigem(),
            domain.getDestino(),
            domain.getTransportadora(),
            domain.getStatus(),
            domain.getPrazoLimite(),
            domain.getCriadaEm(),
            domain.getAtualizadaEm()
        );
    }

    public static Remessa toDomain(RemessaEntity entity) {
        return Remessa.reconstituir(
            entity.getId(),
            new CodigoRastreio(entity.getCodigoRastreio()),
            entity.getOrigem(),
            entity.getDestino(),
            entity.getTransportadora(),
            entity.getStatus(),
            entity.getPrazoLimite(),
            entity.getCriadaEm(),
            entity.getAtualizadaEm()
        );
    }
}