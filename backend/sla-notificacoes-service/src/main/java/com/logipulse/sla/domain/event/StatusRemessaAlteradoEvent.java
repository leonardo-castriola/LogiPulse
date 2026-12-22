package com.logipulse.sla.domain.event;

import java.time.Instant;
import java.util.UUID;

public record StatusRemessaAlteradoEvent(
    UUID remessaId,
    String codigoRastreio,
    String statusAnterior,
    String novoStatus,
    Instant prazoLimite,
    Instant ocorridoEm
) {
}