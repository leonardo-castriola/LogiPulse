package com.logipulse.remessas.infrastructure.persistence;

import com.logipulse.remessas.domain.model.Remessa;
import com.logipulse.remessas.domain.model.StatusRemessa;
import com.logipulse.remessas.domain.valueobject.CodigoRastreio;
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
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@Testcontainers(disabledWithoutDocker = true)
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Import(RemessaRepositoryImpl.class)
class RemessaRepositoryImplTest {

    @Container
    @ServiceConnection
    static PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:16-alpine");

    @Autowired
    private RemessaRepositoryImpl repository;

    @Test
    @DisplayName("Deve persistir, buscar por ID/código, verificar existência e atualizar status no PostgreSQL")
    void devePersistirEConsultarRemessaComPostgreSqlReal() {
        CodigoRastreio codigo = new CodigoRastreio("LP-TC2026A");
        Remessa remessa = Remessa.criar(
            codigo,
            "Belo Horizonte - MG",
            "Curitiba - PR",
            "LogiExpress",
            Instant.now().plus(Duration.ofDays(5))
        );

        Remessa salva = repository.salvar(remessa);
        assertEquals(remessa.getId(), salva.getId());
        assertTrue(repository.existePorCodigo(codigo));

        Optional<Remessa> porId = repository.buscarPorId(salva.getId());
        assertTrue(porId.isPresent());
        assertEquals("LP-TC2026A", porId.get().getCodigoRastreio().valor());

        Optional<Remessa> porCodigo = repository.buscarPorCodigo(codigo);
        assertTrue(porCodigo.isPresent());
        assertEquals(StatusRemessa.CRIADA, porCodigo.get().getStatus());

        salva.avancarStatus(StatusRemessa.COLETADA);
        repository.salvar(salva);

        List<Remessa> todas = repository.listarTodas();
        assertEquals(1, todas.size());
        assertEquals(StatusRemessa.COLETADA, todas.getFirst().getStatus());
    }
}
