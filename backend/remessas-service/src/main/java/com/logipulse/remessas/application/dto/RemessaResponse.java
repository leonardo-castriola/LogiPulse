package com.logipulse.remessas.application.dto;

import com.logipulse.remessas.domain.model.Remessa;
import com.logipulse.remessas.domain.model.StatusRemessa;

import java.time.Instant;
import java.util.UUID;

public record RemessaResponse(
    UUID id,
    String codigoRastreio,
    String origem,
    String destino,
    String transportadora,
    StatusRemessa status,
    Instant prazoLimite,
    boolean atrasada,
    Instant criadaEm,
    Instant atualizadaEm
) {
    public static RemessaResponse fromDomain(Remessa remessa) {
        return new RemessaResponse(
            remessa.getId(),
            remessa.getCodigoRastreio().valor(),
            remessa.getOrigem(),
            remessa.getDestino(),
            remessa.getTransportadora(),
            remessa.getStatus(),
            remessa.getPrazoLimite(),
            remessa.estaAtrasada(Instant.now()),
            remessa.getCriadaEm(),
            remessa.getAtualizadaEm()
        );
    }
}
