package com.logipulse.remessas.domain.model;

import java.util.Set;

public enum StatusRemessa {
    CRIADA,
    COLETADA,
    EM_TRANSITO,
    ATRASADA,
    ENTREGUE;

    public boolean podeTransicionarPara(StatusRemessa destino) {
        if (destino == null || this == destino) {
            return false;
        }
        return switch (this) {
            case CRIADA -> Set.of(COLETADA).contains(destino);
            case COLETADA -> Set.of(EM_TRANSITO, ATRASADA).contains(destino);
            case EM_TRANSITO -> Set.of(ATRASADA, ENTREGUE).contains(destino);
            case ATRASADA -> Set.of(EM_TRANSITO, ENTREGUE).contains(destino);
            case ENTREGUE -> false; // Estado terminal
        };
    }
}