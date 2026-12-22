package com.logipulse.remessas.domain.valueobject;

import java.util.Objects;
import java.util.regex.Pattern;

public record CodigoRastreio(String valor) {

    private static final Pattern PADRAO = Pattern.compile("^LP-[A-Z0-9]{6,12}$");

    public CodigoRastreio {
        Objects.requireNonNull(valor, "O código de rastreio não pode ser nulo.");
        String normalizado = valor.trim().toUpperCase();
        if (!PADRAO.matcher(normalizado).matches()) {
            throw new IllegalArgumentException(
                "Código de rastreio inválido: '%s'. Formato esperado: LP-XXXXXX (6 a 12 caracteres alfanuméricos).".formatted(valor)
            );
        }
        valor = normalizado;
    }

    @Override
    public String toString() {
        return valor;
    }
}