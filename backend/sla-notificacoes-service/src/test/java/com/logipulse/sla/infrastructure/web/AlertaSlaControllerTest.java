package com.logipulse.sla.infrastructure.web;

import com.logipulse.sla.domain.model.AlertaSla;
import com.logipulse.sla.domain.repository.AlertaSlaRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(AlertaSlaController.class)
class AlertaSlaControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private AlertaSlaRepository repository;

    @Test
    @DisplayName("GET /api/v1/alertas-sla deve retornar 200 OK com lista de alertas")
    void deveListarAlertasSla() throws Exception {
        Instant agora = Instant.now();
        AlertaSla alerta = AlertaSla.avaliar(
            UUID.randomUUID(),
            "LP-RJ2026A",
            "ATRASADA",
            agora.plus(Duration.ofHours(48)),
            agora
        );
        when(repository.listarTodos()).thenReturn(List.of(alerta));

        mockMvc.perform(get("/api/v1/alertas-sla"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[0].codigoRastreio").value("LP-RJ2026A"))
            .andExpect(jsonPath("$[0].statusRemessa").value("ATRASADA"))
            .andExpect(jsonPath("$[0].statusSla").value("VIOLADO"));
    }
}
