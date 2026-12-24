package com.logipulse.gateway.config;

import com.logipulse.gateway.web.FallbackController;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(FallbackController.class)
@Import({SecurityConfig.class, CorsConfig.class})
@TestPropertySource(properties = "logipulse.security.enabled=true")
class GatewaySecurityTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private JwtDecoder jwtDecoder;

    @Test
    @DisplayName("Com segurança JWT ativa, rotas /api/** sem token devem retornar 401 Unauthorized")
    void deveBloquearApiSemTokenJwt() throws Exception {
        mockMvc.perform(get("/api/v1/remessas"))
            .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("Com segurança JWT ativa, endpoints /fallback/** permanecem acessíveis")
    void devePermitirFallbackSemToken() throws Exception {
        mockMvc.perform(get("/fallback/remessas"))
            .andExpect(status().isServiceUnavailable());
    }
}
