package com.logipulse.remessas.application.dto;

import com.logipulse.remessas.domain.model.StatusRemessa;
import jakarta.validation.constraints.NotNull;

public record AtualizarStatusRequest(
    @NotNull(message = "O novo status é obrigatório.")
    StatusRemessa novoStatus
) {
}