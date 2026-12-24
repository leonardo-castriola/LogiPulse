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
    @DisplayName("Deve lançar exceção para código de rastreio inválido ou nulo")
    void deveRejeitarCodigoRastreioInvalido() {
        assertThrows(IllegalArgumentException.class, () -> new CodigoRastreio("INVALIDO-123"));
        assertThrows(IllegalArgumentException.class, () -> new CodigoRastreio(""));
        assertThrows(NullPointerException.class, () -> new CodigoRastreio(null));
    }

    @Test
    @DisplayName("Deve rejeitar criação com prazo no passado ou campos obrigatórios vazios")
    void deveRejeitarCriacaoComDadosInvalidos() {
        CodigoRastreio codigo = new CodigoRastreio("LP-ABC123");
        Instant futuro = Instant.now().plus(Duration.ofDays(2));
        Instant passado = Instant.now().minus(Duration.ofHours(1));

        assertThrows(IllegalArgumentException.class, () ->
            Remessa.criar(codigo, "RJ", "SP", "LogiExpress", passado));
        assertThrows(IllegalArgumentException.class, () ->
            Remessa.criar(codigo, "RJ", "SP", "LogiExpress", null));
        assertThrows(IllegalArgumentException.class, () ->
            Remessa.criar(codigo, "   ", "SP", "LogiExpress", futuro));
        assertThrows(IllegalArgumentException.class, () ->
            Remessa.criar(codigo, "RJ", "", "LogiExpress", futuro));
        assertThrows(IllegalArgumentException.class, () ->
            Remessa.criar(codigo, "RJ", "SP", null, futuro));
    }

    @Test
    @DisplayName("Deve criar remessa com status inicial CRIADA e campos normalizados")
    void deveCriarRemessaComStatusInicialCriada() {
        Remessa remessa = Remessa.criar(
            new CodigoRastreio("lp-abc123"),
            " Rio de Janeiro - RJ ",
            " São Paulo - SP ",
            " LogiExpress ",
            Instant.now().plus(Duration.ofDays(3))
        );

        assertNotNull(remessa.getId());
        assertEquals(StatusRemessa.CRIADA, remessa.getStatus());
        assertEquals("LP-ABC123", remessa.getCodigoRastreio().valor());
        assertEquals("Rio de Janeiro - RJ", remessa.getOrigem());
        assertEquals("São Paulo - SP", remessa.getDestino());
        assertEquals("LogiExpress", remessa.getTransportadora());
        assertNotNull(remessa.getCriadaEm());
        assertEquals(remessa.getCriadaEm(), remessa.getAtualizadaEm());
    }

    @Test
    @DisplayName("Deve avançar fluxo completo e emitir evento de domínio")
    void deveAvancarFluxoCompletoEEmitirEvento() {
        Remessa remessa = criarRemessaValida();

        StatusRemessaAlteradoEvent ev1 = remessa.avancarStatus(StatusRemessa.COLETADA);
        assertEquals(remessa.getId(), ev1.remessaId());
        assertEquals("LP-ABC123", ev1.codigoRastreio());
        assertEquals(StatusRemessa.CRIADA, ev1.statusAnterior());
        assertEquals(StatusRemessa.COLETADA, ev1.novoStatus());

        StatusRemessaAlteradoEvent ev2 = remessa.avancarStatus(StatusRemessa.EM_TRANSITO);
        assertEquals(StatusRemessa.COLETADA, ev2.statusAnterior());
        assertEquals(StatusRemessa.EM_TRANSITO, ev2.novoStatus());

        StatusRemessaAlteradoEvent ev3 = remessa.avancarStatus(StatusRemessa.ENTREGUE);
        assertEquals(StatusRemessa.EM_TRANSITO, ev3.statusAnterior());
        assertEquals(StatusRemessa.ENTREGUE, ev3.novoStatus());
        assertEquals(StatusRemessa.ENTREGUE, remessa.getStatus());
    }

    @Test
    @DisplayName("Deve permitir transições envolvendo ATRASADA (COLETADA -> ATRASADA -> EM_TRANSITO -> ENTREGUE)")
    void devePermitirTransicoesDeRecuperacaoDeAtraso() {
        Remessa remessa = criarRemessaValida();
        remessa.avancarStatus(StatusRemessa.COLETADA);
        remessa.avancarStatus(StatusRemessa.ATRASADA);
        assertEquals(StatusRemessa.ATRASADA, remessa.getStatus());

        remessa.avancarStatus(StatusRemessa.EM_TRANSITO);
        assertEquals(StatusRemessa.EM_TRANSITO, remessa.getStatus());

        remessa.avancarStatus(StatusRemessa.ATRASADA);
        remessa.avancarStatus(StatusRemessa.ENTREGUE);
        assertEquals(StatusRemessa.ENTREGUE, remessa.getStatus());
    }

    @Test
    @DisplayName("Deve bloquear transições inválidas, nulas ou para o mesmo status")
    void deveBloquearTransicoesInvalidas() {
        Remessa remessa = criarRemessaValida();
        assertThrows(TransicaoStatusInvalidaException.class, () -> remessa.avancarStatus(StatusRemessa.ENTREGUE));
        assertThrows(TransicaoStatusInvalidaException.class, () -> remessa.avancarStatus(StatusRemessa.CRIADA));
        assertThrows(TransicaoStatusInvalidaException.class, () -> remessa.avancarStatus(null));
    }

    @Test
    @DisplayName("Deve bloquear qualquer alteração após ENTREGUE")
    void deveBloquearAlteracaoAposEntregue() {
        Remessa remessa = criarRemessaValida();
        remessa.avancarStatus(StatusRemessa.COLETADA);
        remessa.avancarStatus(StatusRemessa.EM_TRANSITO);
        remessa.avancarStatus(StatusRemessa.ENTREGUE);

        assertThrows(TransicaoStatusInvalidaException.class, () -> remessa.avancarStatus(StatusRemessa.ATRASADA));
        assertThrows(TransicaoStatusInvalidaException.class, () -> remessa.avancarStatus(StatusRemessa.EM_TRANSITO));
    }

    @Test
    @DisplayName("Deve avaliar atraso corretamente antes do prazo, após o prazo e quando entregue")
    void deveAvaliarAtrasoCorretamente() {
        Remessa remessa = criarRemessaValida();
        Instant antesDoPrazo = Instant.now().plus(Duration.ofDays(1));
        Instant aposPrazo = Instant.now().plus(Duration.ofDays(10));

        assertFalse(remessa.estaAtrasada(antesDoPrazo));
        assertTrue(remessa.estaAtrasada(aposPrazo));

        remessa.avancarStatus(StatusRemessa.COLETADA);
        remessa.avancarStatus(StatusRemessa.EM_TRANSITO);
        remessa.avancarStatus(StatusRemessa.ENTREGUE);

        assertFalse(remessa.estaAtrasada(aposPrazo));
    }
}
