package com.logipulse.remessas.application.dto;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.Instant;

public record CriarRemessaRequest(
    @NotBlank(message = "O código de rastreio é obrigatório.")
    String codigoRastreio,

    @NotBlank(message = "A origem é obrigatória.")
    String origem,

    @NotBlank(message = "O destino é obrigatório.")
    String destino,

    @NotBlank(message = "A transportadora é obrigatória.")
    String transportadora,

    @NotNull(message = "O prazo limite é obrigatório.")
    @Future(message = "O prazo limite deve ser uma data futura.")
    Instant prazoLimite
) {
}