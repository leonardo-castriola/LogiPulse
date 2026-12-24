package com.logipulse.sla.infrastructure.persistence;

import com.logipulse.sla.domain.model.AlertaSla;
import com.logipulse.sla.domain.model.StatusSla;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.context.annotation.Import;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

@DataJpaTest
@Testcontainers(disabledWithoutDocker = true)
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Import(AlertaSlaRepositoryImpl.class)
class AlertaSlaRepositoryImplTest {

    @Container
    @ServiceConnection
    static PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:16-alpine");

    @Autowired
    private AlertaSlaRepositoryImpl repository;

    @Test
    @DisplayName("Deve persistir e listar alertas de SLA no PostgreSQL real via Testcontainers")
    void devePersistirEListarAlertasComPostgreSqlReal() {
        Instant agora = Instant.now();
        AlertaSla alerta = AlertaSla.avaliar(
            UUID.randomUUID(),
            "LP-TC2026B",
            "ATRASADA",
            agora.plus(Duration.ofHours(24)),
            agora
        );

        AlertaSla salvo = repository.salvar(alerta);
        assertNotNull(salvo.getId());
        assertNotNull(salvo.getEventId());
        assertEquals(StatusSla.VIOLADO, salvo.getStatusSla());
        assertEquals(salvo.getId(), repository.buscarPorEventId(salvo.getEventId()).orElseThrow().getId());

        List<AlertaSla> todos = repository.listarTodos();
        assertEquals(1, todos.size());
        assertEquals("LP-TC2026B", todos.getFirst().getCodigoRastreio());
        assertEquals(StatusSla.VIOLADO, todos.getFirst().getStatusSla());
    }
}
