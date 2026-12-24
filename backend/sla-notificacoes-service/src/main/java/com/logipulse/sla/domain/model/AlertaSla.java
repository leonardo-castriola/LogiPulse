package com.logipulse.sla.domain.model;

import java.time.Duration;
import java.time.Instant;
import java.util.UUID;

public class AlertaSla {

    private final UUID id;
    private final UUID eventId;
    private final UUID remessaId;
    private final String codigoRastreio;
    private final String statusRemessa;
    private final StatusSla statusSla;
    private final String mensagem;
    private final Instant prazoLimite;
    private final Instant avaliadoEm;

    public AlertaSla(
        UUID id,
        UUID eventId,
        UUID remessaId,
        String codigoRastreio,
        String statusRemessa,
        StatusSla statusSla,
        String mensagem,
        Instant prazoLimite,
        Instant avaliadoEm
    ) {
        this.id = id;
        this.eventId = eventId;
        this.remessaId = remessaId;
        this.codigoRastreio = codigoRastreio;
        this.statusRemessa = statusRemessa;
        this.statusSla = statusSla;
        this.mensagem = mensagem;
        this.prazoLimite = prazoLimite;
        this.avaliadoEm = avaliadoEm;
    }

    public static AlertaSla avaliar(
        UUID remessaId,
        String codigoRastreio,
        String novoStatus,
        Instant prazoLimite,
        Instant ocorridoEm
    ) {
        return avaliar(UUID.randomUUID(), remessaId, codigoRastreio, novoStatus, prazoLimite, ocorridoEm);
    }

    public static AlertaSla avaliar(
        UUID eventId,
        UUID remessaId,
        String codigoRastreio,
        String novoStatus,
        Instant prazoLimite,
        Instant ocorridoEm
    ) {
        StatusSla statusCalculado;
        String mensagem;

        if (ocorridoEm.isAfter(prazoLimite) || "ATRASADA".equalsIgnoreCase(novoStatus)) {
            statusCalculado = StatusSla.VIOLADO;
            mensagem = "SLA violado: a remessa %s está atrasada em relação ao prazo limite.".formatted(codigoRastreio);
        } else if (!"ENTREGUE".equalsIgnoreCase(novoStatus)
            && Duration.between(ocorridoEm, prazoLimite).toHours() <= 24) {
            statusCalculado = StatusSla.EM_RISCO;
            mensagem = "Atenção: menos de 24h restantes para entrega da remessa %s.".formatted(codigoRastreio);
        } else {
            statusCalculado = StatusSla.NO_PRAZO;
            mensagem = "Remessa %s dentro do prazo de SLA (status: %s).".formatted(codigoRastreio, novoStatus);
        }

        return new AlertaSla(
            UUID.randomUUID(),
            eventId != null ? eventId : UUID.randomUUID(),
            remessaId,
            codigoRastreio,
            novoStatus,
            statusCalculado,
            mensagem,
            prazoLimite,
            Instant.now()
        );
    }

    public UUID getId() { return id; }
    public UUID getEventId() { return eventId; }
    public UUID getRemessaId() { return remessaId; }
    public String getCodigoRastreio() { return codigoRastreio; }
    public String getStatusRemessa() { return statusRemessa; }
    public StatusSla getStatusSla() { return statusSla; }
    public String getMensagem() { return mensagem; }
    public Instant getPrazoLimite() { return prazoLimite; }
    public Instant getAvaliadoEm() { return avaliadoEm; }
}
