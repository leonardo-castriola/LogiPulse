package com.logipulse.sla.infrastructure.config;

import com.logipulse.sla.application.usecase.ProcessarEventoSlaUseCase;
import com.logipulse.sla.domain.repository.AlertaSlaRepository;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class UseCaseConfig {

    @Bean
    public ProcessarEventoSlaUseCase processarEventoSlaUseCase(AlertaSlaRepository repository) {
        return new ProcessarEventoSlaUseCase(repository);
    }
}