package com.logipulse.remessas.infrastructure.persistence;

import com.logipulse.remessas.domain.model.StatusRemessa;
import jakarta.persistence.*;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "remessas")
public class RemessaEntity {

    @Id
    private UUID id;

    @Column(name = "codigo_rastreio", nullable = false, unique = true, length = 20)
    private String codigoRastreio;

    @Column(nullable = false, length = 150)
    private String origem;

    @Column(nullable = false, length = 150)
    private String destino;

    @Column(nullable = false, length = 100)
    private String transportadora;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private StatusRemessa status;

    @Column(name = "prazo_limite", nullable = false)
    private Instant prazoLimite;

    @Column(name = "criada_em", nullable = false, updatable = false)
    private Instant criadaEm;

    @Column(name = "atualizada_em", nullable = false)
    private Instant atualizadaEm;

    protected RemessaEntity() {
        // Construtor exigido pelo JPA
    }

    public RemessaEntity(
        UUID id, String codigoRastreio, String origem, String destino,
        String transportadora, StatusRemessa status, Instant prazoLimite,
        Instant criadaEm, Instant atualizadaEm
    ) {
        this.id = id;
        this.codigoRastreio = codigoRastreio;
        this.origem = origem;
        this.destino = destino;
        this.transportadora = transportadora;
        this.status = status;
        this.prazoLimite = prazoLimite;
        this.criadaEm = criadaEm;
        this.atualizadaEm = atualizadaEm;
    }

    public UUID getId() { return id; }
    public String getCodigoRastreio() { return codigoRastreio; }
    public String getOrigem() { return origem; }
    public String getDestino() { return destino; }
    public String getTransportadora() { return transportadora; }
    public StatusRemessa getStatus() { return status; }
    public Instant getPrazoLimite() { return prazoLimite; }
    public Instant getCriadaEm() { return criadaEm; }
    public Instant getAtualizadaEm() { return atualizadaEm; }
}