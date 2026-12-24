package com.logipulse.sla.domain.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.time.Instant;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AlertaSlaTest {

    @Test
    @DisplayName("Deve classificar como NO_PRAZO quando faltam mais de 24h para o prazo limite")
    void deveClassificarComoNoPrazo() {
        UUID remessaId = UUID.randomUUID();
        Instant agora = Instant.now();
        Instant prazo = agora.plus(Duration.ofHours(25));

        AlertaSla alerta = AlertaSla.avaliar(remessaId, "LP-RJ2026A", "COLETADA", prazo, agora);

        assertNotNull(alerta.getId());
        assertEquals(remessaId, alerta.getRemessaId());
        assertEquals("LP-RJ2026A", alerta.getCodigoRastreio());
        assertEquals("COLETADA", alerta.getStatusRemessa());
        assertEquals(prazo, alerta.getPrazoLimite());
        assertNotNull(alerta.getAvaliadoEm());
        assertEquals(StatusSla.NO_PRAZO, alerta.getStatusSla());
        assertTrue(alerta.getMensagem().contains("dentro do prazo"));
    }

    @Test
    @DisplayName("Deve classificar como EM_RISCO no limite exato de 24h restantes quando não entregue")
    void deveClassificarComoEmRiscoNoLimiteDe24Horas() {
        Instant agora = Instant.now();
        Instant prazo = agora.plus(Duration.ofHours(24));

        AlertaSla alerta = AlertaSla.avaliar(UUID.randomUUID(), "LP-RJ2026B", "EM_TRANSITO", prazo, agora);

        assertEquals(StatusSla.EM_RISCO, alerta.getStatusSla());
        assertTrue(alerta.getMensagem().contains("menos de 24h"));
    }

    @Test
    @DisplayName("Deve classificar como NO_PRAZO quando remessa foi ENTREGUE dentro das 24h finais (case-insensitive)")
    void deveClassificarComoNoPrazoQuandoEntregueDentroDoPrazo() {
        Instant agora = Instant.now();
        Instant prazo = agora.plus(Duration.ofHours(6));

        AlertaSla alerta = AlertaSla.avaliar(UUID.randomUUID(), "LP-RJ2026C", "entregue", prazo, agora);

        assertEquals(StatusSla.NO_PRAZO, alerta.getStatusSla());
    }

    @Test
    @DisplayName("Deve classificar como VIOLADO quando evento ocorre após o prazo limite mesmo se ENTREGUE")
    void deveClassificarComoVioladoQuandoAposPrazoLimite() {
        Instant agora = Instant.now();
        Instant prazoPassado = agora.minus(Duration.ofMinutes(1));

        AlertaSla alerta = AlertaSla.avaliar(UUID.randomUUID(), "LP-RJ2026D", "ENTREGUE", prazoPassado, agora);

        assertEquals(StatusSla.VIOLADO, alerta.getStatusSla());
        assertTrue(alerta.getMensagem().contains("SLA violado"));
    }

    @Test
    @DisplayName("Deve classificar como VIOLADO quando status da remessa é ATRASADA (case-insensitive)")
    void deveClassificarComoVioladoQuandoStatusAtrasada() {
        Instant agora = Instant.now();
        Instant prazoFuturo = agora.plus(Duration.ofHours(72));

        AlertaSla alerta = AlertaSla.avaliar(UUID.randomUUID(), "LP-RJ2026E", "atrasada", prazoFuturo, agora);

        assertEquals(StatusSla.VIOLADO, alerta.getStatusSla());
        assertTrue(alerta.getMensagem().contains("SLA violado"));
    }
}
