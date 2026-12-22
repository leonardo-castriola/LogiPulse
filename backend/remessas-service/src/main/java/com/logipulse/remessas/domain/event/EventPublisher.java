package com.logipulse.remessas.domain.event;

public interface EventPublisher {
    void publicarStatusAlterado(StatusRemessaAlteradoEvent evento);
}