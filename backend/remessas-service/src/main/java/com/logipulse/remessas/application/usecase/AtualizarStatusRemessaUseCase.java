package com.logipulse.remessas.application.usecase;

import com.logipulse.remessas.application.dto.RemessaResponse;
import com.logipulse.remessas.domain.event.StatusRemessaAlteradoEvent;
import com.logipulse.remessas.domain.model.Remessa;
import com.logipulse.remessas.domain.model.StatusRemessa;
import com.logipulse.remessas.domain.repository.RemessaRepository;

import java.util.NoSuchElementException;
import java.util.UUID;

public class AtualizarStatusRemessaUseCase {

    private final RemessaRepository remessaRepository;

    public AtualizarStatusRemessaUseCase(RemessaRepository remessaRepository) {
        this.remessaRepository = remessaRepository;
    }

    public RemessaResponse executar(UUID remessaId, StatusRemessa novoStatus) {
        Remessa remessa = remessaRepository.buscarPorId(remessaId)
            .orElseThrow(() -> new NoSuchElementException("Remessa não encontrada: " + remessaId));

        StatusRemessaAlteradoEvent evento = remessa.avancarStatus(novoStatus);
        Remessa atualizada = remessaRepository.salvar(remessa);

        // Na próxima etapa, publicaremos 'evento' no RabbitMQ aqui!
        return RemessaResponse.fromDomain(atualizada);
    }
}