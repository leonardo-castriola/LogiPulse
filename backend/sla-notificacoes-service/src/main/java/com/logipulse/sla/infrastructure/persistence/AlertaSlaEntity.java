package com.logipulse.sla.infrastructure.persistence;

import com.logipulse.sla.domain.model.StatusSla;
import jakarta.persistence.*;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "alertas_sla")
public class AlertaSlaEntity {

    @Id
    private UUID id;

    @Column(name = "event_id", unique = true)
    private UUID eventId;

    @Column(name = "remessa_id", nullable = false)
    private UUID remessaId;

    @Column(name = "codigo_rastreio", nullable = false, length = 20)
    private String codigoRastreio;

    @Column(name = "status_remessa", nullable = false, length = 30)
    private String statusRemessa;

    @Enumerated(EnumType.STRING)
    @Column(name = "status_sla", nullable = false, length = 20)
    private StatusSla statusSla;

    @Column(nullable = false, length = 300)
    private String mensagem;

    @Column(name = "prazo_limite", nullable = false)
    private Instant prazoLimite;

    @Column(name = "avaliado_em", nullable = false)
    private Instant avaliadoEm;

    protected AlertaSlaEntity() {}

    public AlertaSlaEntity(
        UUID id, UUID eventId, UUID remessaId, String codigoRastreio, String statusRemessa,
        StatusSla statusSla, String mensagem, Instant prazoLimite, Instant avaliadoEm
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
