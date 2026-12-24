package com.logipulse.gateway.web;

import com.logipulse.gateway.config.CorsConfig;
import com.logipulse.gateway.config.SecurityConfig;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(FallbackController.class)
@Import({SecurityConfig.class, CorsConfig.class})
class FallbackControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    @DisplayName("GET /fallback/remessas deve retornar 503 Service Unavailable em formato ProblemDetail")
    void deveRetornar503ParaRemessas() throws Exception {
        mockMvc.perform(get("/fallback/remessas"))
            .andExpect(status().isServiceUnavailable())
            .andExpect(jsonPath("$.status").value(503))
            .andExpect(jsonPath("$.service").value("remessas-service"))
            .andExpect(jsonPath("$.detail").exists());
    }

    @Test
    @DisplayName("GET /fallback/sla deve retornar 503 Service Unavailable em formato ProblemDetail")
    void deveRetornar503ParaSla() throws Exception {
        mockMvc.perform(get("/fallback/sla"))
            .andExpect(status().isServiceUnavailable())
            .andExpect(jsonPath("$.status").value(503))
            .andExpect(jsonPath("$.service").value("sla-notificacoes-service"))
            .andExpect(jsonPath("$.detail").exists());
    }
}
