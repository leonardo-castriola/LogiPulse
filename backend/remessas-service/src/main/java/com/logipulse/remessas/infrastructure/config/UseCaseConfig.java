package com.logipulse.remessas.infrastructure.config;

import com.logipulse.remessas.application.usecase.AtualizarStatusRemessaUseCase;
import com.logipulse.remessas.application.usecase.CriarRemessaUseCase;
import com.logipulse.remessas.domain.event.EventPublisher;
import com.logipulse.remessas.domain.repository.RemessaRepository;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class UseCaseConfig {

    @Bean
    public CriarRemessaUseCase criarRemessaUseCase(RemessaRepository remessaRepository) {
        return new CriarRemessaUseCase(remessaRepository);
    }

    @Bean
    public AtualizarStatusRemessaUseCase atualizarStatusRemessaUseCase(
        RemessaRepository remessaRepository,
        EventPublisher eventPublisher
    ) {
        return new AtualizarStatusRemessaUseCase(remessaRepository, eventPublisher);
    }
}