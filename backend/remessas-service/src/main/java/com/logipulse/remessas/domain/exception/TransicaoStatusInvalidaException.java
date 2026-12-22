package com.logipulse.remessas.domain.exception;

import com.logipulse.remessas.domain.model.StatusRemessa;

public class TransicaoStatusInvalidaException extends RuntimeException {

    public TransicaoStatusInvalidaException(StatusRemessa atual, StatusRemessa destino) {
        super("Transição de status inválida: não é permitido alterar de '%s' para '%s'."
            .formatted(atual, destino));
    }
}