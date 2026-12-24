package com.logipulse.remessas.domain.event;

import com.logipulse.remessas.domain.model.StatusRemessa;

import java.time.Instant;
import java.util.UUID;

public record StatusRemessaAlteradoEvent(
    UUID eventId,
    UUID remessaId,
    String codigoRastreio,
    StatusRemessa statusAnterior,
    StatusRemessa novoStatus,
    Instant prazoLimite,
    Instant ocorridoEm
) {
}
