package com.logipulse.sla.application.usecase;

import com.logipulse.sla.domain.event.StatusRemessaAlteradoEvent;
import com.logipulse.sla.domain.model.AlertaSla;
import com.logipulse.sla.domain.model.StatusSla;
import com.logipulse.sla.domain.repository.AlertaSlaRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class ProcessarEventoSlaUseCaseTest {

    @Test
    @DisplayName("Deve ignorar evento duplicado com mesmo eventId por idempotência")
    void deveIgnorarEventoDuplicadoPorIdempotencia() {
        AlertaSlaRepository repository = mock(AlertaSlaRepository.class);
        ProcessarEventoSlaUseCase useCase = new ProcessarEventoSlaUseCase(repository);

        UUID eventId = UUID.randomUUID();
        UUID remessaId = UUID.randomUUID();
        Instant agora = Instant.now();
        Instant prazo = agora.plus(Duration.ofHours(48));

        AlertaSla alertaExistente = AlertaSla.avaliar(eventId, remessaId, "LP-IDEMP01", "COLETADA", prazo, agora);
        when(repository.buscarPorEventId(eventId)).thenReturn(Optional.of(alertaExistente));

        StatusRemessaAlteradoEvent eventoDuplicado = new StatusRemessaAlteradoEvent(
            eventId, remessaId, "LP-IDEMP01", "CRIADA", "COLETADA", prazo, agora
        );

        AlertaSla resultado = useCase.executar(eventoDuplicado);

        assertEquals(alertaExistente.getId(), resultado.getId());
        assertEquals(StatusSla.NO_PRAZO, resultado.getStatusSla());
        verify(repository, never()).salvar(any());
    }

    @Test
    @DisplayName("Deve processar e persistir evento inédito normalmente")
    void deveProcessarEventoInedito() {
        AlertaSlaRepository repository = mock(AlertaSlaRepository.class);
        ProcessarEventoSlaUseCase useCase = new ProcessarEventoSlaUseCase(repository);

        UUID eventId = UUID.randomUUID();
        UUID remessaId = UUID.randomUUID();
        Instant agora = Instant.now();
        Instant prazo = agora.plus(Duration.ofHours(48));

        when(repository.buscarPorEventId(eventId)).thenReturn(Optional.empty());
        when(repository.salvar(any(AlertaSla.class))).thenAnswer(inv -> inv.getArgument(0));

        StatusRemessaAlteradoEvent evento = new StatusRemessaAlteradoEvent(
            eventId, remessaId, "LP-IDEMP02", "COLETADA", "ATRASADA", prazo, agora
        );

        AlertaSla resultado = useCase.executar(evento);

        assertEquals(eventId, resultado.getEventId());
        assertEquals(StatusSla.VIOLADO, resultado.getStatusSla());
        verify(repository, times(1)).salvar(any(AlertaSla.class));
    }
}
