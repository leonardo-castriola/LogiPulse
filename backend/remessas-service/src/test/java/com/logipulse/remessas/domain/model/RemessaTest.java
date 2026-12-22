package com.logipulse.remessas.domain.model;

import com.logipulse.remessas.domain.event.StatusRemessaAlteradoEvent;
import com.logipulse.remessas.domain.exception.TransicaoStatusInvalidaException;
import com.logipulse.remessas.domain.valueobject.CodigoRastreio;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.time.Instant;

import static org.junit.jupiter.api.Assertions.*;

class RemessaTest {

    private Remessa criarRemessaValida() {
        return Remessa.criar(
            new CodigoRastreio("lp-abc123"),
            "Rio de Janeiro - RJ",
            "São Paulo - SP",
            "LogiExpress",
            Instant.now().plus(Duration.ofDays(3))
        );
    }

    @Test
    @DisplayName("Deve normalizar código de rastreio válido para maiúsculo")
    void deveNormalizarCodigoRastreioValido() {
        CodigoRastreio codigo = new CodigoRastreio(" lp-ab12cd ");
        assertEquals("LP-AB12CD", codigo.valor());
    }

    @Test
    @DisplayName("Deve lançar exceção para código de rastreio inválido")
    void deveRejeitarCodigoRastreioInvalido() {
        assertThrows(IllegalArgumentException.class, () -> new CodigoRastreio("INVALIDO-123"));
    }

    @Test
    @DisplayName("Deve criar remessa com status inicial CRIADA")
    void deveCriarRemessaComStatusInicialCriada() {
        Remessa remessa = criarRemessaValida();
        assertNotNull(remessa.getId());
        assertEquals(StatusRemessa.CRIADA, remessa.getStatus());
        assertEquals("LP-ABC123", remessa.getCodigoRastreio().valor());
    }

    @Test
    @DisplayName("Deve avançar fluxo completo e emitir evento de domínio")
    void deveAvancarFluxoCompletoEEmitirEvento() {
        Remessa remessa = criarRemessaValida();

        StatusRemessaAlteradoEvent ev1 = remessa.avancarStatus(StatusRemessa.COLETADA);
        assertEquals(StatusRemessa.CRIADA, ev1.statusAnterior());
        assertEquals(StatusRemessa.COLETADA, ev1.novoStatus());

        StatusRemessaAlteradoEvent ev2 = remessa.avancarStatus(StatusRemessa.EM_TRANSITO);
        assertEquals(StatusRemessa.EM_TRANSITO, ev2.novoStatus());

        StatusRemessaAlteradoEvent ev3 = remessa.avancarStatus(StatusRemessa.ENTREGUE);
        assertEquals(StatusRemessa.ENTREGUE, ev3.novoStatus());
        assertEquals(StatusRemessa.ENTREGUE, remessa.getStatus());
    }

    @Test
    @DisplayName("Deve bloquear transição inválida de CRIADA direto para ENTREGUE")
    void deveBloquearTransicaoInvalida() {
        Remessa remessa = criarRemessaValida();
        assertThrows(TransicaoStatusInvalidaException.class, () -> remessa.avancarStatus(StatusRemessa.ENTREGUE));
    }

    @Test
    @DisplayName("Deve bloquear qualquer alteração após ENTREGUE")
    void deveBloquearAlteracaoAposEntregue() {
        Remessa remessa = criarRemessaValida();
        remessa.avancarStatus(StatusRemessa.COLETADA);
        remessa.avancarStatus(StatusRemessa.EM_TRANSITO);
        remessa.avancarStatus(StatusRemessa.ENTREGUE);

        assertThrows(TransicaoStatusInvalidaException.class, () -> remessa.avancarStatus(StatusRemessa.ATRASADA));
    }

    @Test
    @DisplayName("Deve detectar remessa atrasada quando referência ultrapassa prazo limite")
    void deveDetectarRemessaAtrasada() {
        Remessa remessa = criarRemessaValida();
        Instant futuro = Instant.now().plus(Duration.ofDays(10));
        assertTrue(remessa.estaAtrasada(futuro));
    }
}