package com.logipulse.remessas.application.usecase;

import com.logipulse.remessas.application.dto.RemessaResponse;
import com.logipulse.remessas.domain.event.EventPublisher;
import com.logipulse.remessas.domain.event.StatusRemessaAlteradoEvent;
import com.logipulse.remessas.domain.model.Remessa;
import com.logipulse.remessas.domain.model.StatusRemessa;
import com.logipulse.remessas.domain.repository.RemessaRepository;
import org.springframework.transaction.annotation.Transactional;

import java.util.NoSuchElementException;
import java.util.UUID;

public class AtualizarStatusRemessaUseCase {

    private final RemessaRepository remessaRepository;
    private final EventPublisher eventPublisher;

    public AtualizarStatusRemessaUseCase(RemessaRepository remessaRepository, EventPublisher eventPublisher) {
        this.remessaRepository = remessaRepository;
        this.eventPublisher = eventPublisher;
    }

    @Transactional
    public RemessaResponse executar(UUID remessaId, StatusRemessa novoStatus) {
        Remessa remessa = remessaRepository.buscarPorId(remessaId)
            .orElseThrow(() -> new NoSuchElementException("Remessa não encontrada: " + remessaId));

        StatusRemessaAlteradoEvent evento = remessa.avancarStatus(novoStatus);
        Remessa atualizada = remessaRepository.salvar(remessa);

        eventPublisher.publicarStatusAlterado(evento);
        return RemessaResponse.fromDomain(atualizada);
    }
}
