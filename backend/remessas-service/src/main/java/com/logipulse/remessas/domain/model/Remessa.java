package com.logipulse.remessas.domain.model;

import com.logipulse.remessas.domain.event.StatusRemessaAlteradoEvent;
import com.logipulse.remessas.domain.exception.TransicaoStatusInvalidaException;
import com.logipulse.remessas.domain.valueobject.CodigoRastreio;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

public class Remessa {

    private final UUID id;
    private final CodigoRastreio codigoRastreio;
    private final String origem;
    private final String destino;
    private final String transportadora;
    private StatusRemessa status;
    private final Instant prazoLimite;
    private final Instant criadaEm;
    private Instant atualizadaEm;

    private Remessa(
        UUID id,
        CodigoRastreio codigoRastreio,
        String origem,
        String destino,
        String transportadora,
        StatusRemessa status,
        Instant prazoLimite,
        Instant criadaEm,
        Instant atualizadaEm
    ) {
        this.id = Objects.requireNonNull(id, "ID da remessa é obrigatório.");
        this.codigoRastreio = Objects.requireNonNull(codigoRastreio, "Código de rastreio é obrigatório.");
        this.origem = validarTextoObrigatorio(origem, "Origem");
        this.destino = validarTextoObrigatorio(destino, "Destino");
        this.transportadora = validarTextoObrigatorio(transportadora, "Transportadora");
        this.status = Objects.requireNonNull(status, "Status é obrigatório.");
        this.prazoLimite = Objects.requireNonNull(prazoLimite, "Prazo limite é obrigatório.");
        this.criadaEm = Objects.requireNonNull(criadaEm, "Data de criação é obrigatória.");
        this.atualizadaEm = Objects.requireNonNull(atualizadaEm, "Data de atualização é obrigatória.");
    }

    public static Remessa criar(
        CodigoRastreio codigoRastreio,
        String origem,
        String destino,
        String transportadora,
        Instant prazoLimite
    ) {
        Instant agora = Instant.now();
        if (prazoLimite == null || !prazoLimite.isAfter(agora)) {
            throw new IllegalArgumentException("O prazo limite de entrega deve ser uma data futura.");
        }
        return new Remessa(
            UUID.randomUUID(),
            codigoRastreio,
            origem,
            destino,
            transportadora,
            StatusRemessa.CRIADA,
            prazoLimite,
            agora,
            agora
        );
    }

    public static Remessa reconstituir(
        UUID id,
        CodigoRastreio codigoRastreio,
        String origem,
        String destino,
        String transportadora,
        StatusRemessa status,
        Instant prazoLimite,
        Instant criadaEm,
        Instant atualizadaEm
    ) {
        return new Remessa(id, codigoRastreio, origem, destino, transportadora, status, prazoLimite, criadaEm, atualizadaEm);
    }

    public StatusRemessaAlteradoEvent avancarStatus(StatusRemessa novoStatus) {
        if (!this.status.podeTransicionarPara(novoStatus)) {
            throw new TransicaoStatusInvalidaException(this.status, novoStatus);
        }

        StatusRemessa anterior = this.status;
        Instant agora = Instant.now();
        this.status = novoStatus;
        this.atualizadaEm = agora;

        return new StatusRemessaAlteradoEvent(
            UUID.randomUUID(),
            this.id,
            this.codigoRastreio.valor(),
            anterior,
            novoStatus,
            this.prazoLimite,
            agora
        );
    }

    public boolean estaAtrasada(Instant referencia) {
        return this.status != StatusRemessa.ENTREGUE && referencia.isAfter(this.prazoLimite);
    }

    private static String validarTextoObrigatorio(String valor, String campo) {
        if (valor == null || valor.trim().isEmpty()) {
            throw new IllegalArgumentException(campo + " não pode ser nulo ou vazio.");
        }
        return valor.trim();
    }

    public UUID getId() { return id; }
    public CodigoRastreio getCodigoRastreio() { return codigoRastreio; }
    public String getOrigem() { return origem; }
    public String getDestino() { return destino; }
    public String getTransportadora() { return transportadora; }
    public StatusRemessa getStatus() { return status; }
    public Instant getPrazoLimite() { return prazoLimite; }
    public Instant getCriadaEm() { return criadaEm; }
    public Instant getAtualizadaEm() { return atualizadaEm; }
}