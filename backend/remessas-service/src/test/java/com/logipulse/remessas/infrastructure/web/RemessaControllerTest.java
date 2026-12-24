package com.logipulse.remessas.infrastructure.web;

import com.logipulse.remessas.application.dto.CriarRemessaRequest;
import com.logipulse.remessas.application.dto.RemessaResponse;
import com.logipulse.remessas.application.usecase.AtualizarStatusRemessaUseCase;
import com.logipulse.remessas.application.usecase.CriarRemessaUseCase;
import com.logipulse.remessas.domain.exception.TransicaoStatusInvalidaException;
import com.logipulse.remessas.domain.model.Remessa;
import com.logipulse.remessas.domain.model.StatusRemessa;
import com.logipulse.remessas.domain.repository.RemessaRepository;
import com.logipulse.remessas.domain.valueobject.CodigoRastreio;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(RemessaController.class)
@Import(GlobalExceptionHandler.class)
class RemessaControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private CriarRemessaUseCase criarRemessaUseCase;

    @MockitoBean
    private AtualizarStatusRemessaUseCase atualizarStatusRemessaUseCase;

    @MockitoBean
    private RemessaRepository remessaRepository;

    private Remessa criarRemessaExemplo() {
        return Remessa.criar(
            new CodigoRastreio("LP-RJ2026A"),
            "Rio de Janeiro - RJ",
            "São Paulo - SP",
            "LogiExpress",
            Instant.now().plus(Duration.ofDays(3))
        );
    }

    @Test
    @DisplayName("POST /api/v1/remessas deve retornar 201 Created com payload válido")
    void deveCriarRemessaComSucesso() throws Exception {
        Remessa remessa = criarRemessaExemplo();
        when(criarRemessaUseCase.executar(any(CriarRemessaRequest.class)))
            .thenReturn(RemessaResponse.fromDomain(remessa));

        String body = """
            {
              "codigoRastreio": "LP-RJ2026A",
              "origem": "Rio de Janeiro - RJ",
              "destino": "São Paulo - SP",
              "transportadora": "LogiExpress",
              "prazoLimite": "2027-01-15T18:00:00Z"
            }
            """;

        mockMvc.perform(post("/api/v1/remessas")
                .contentType(MediaType.APPLICATION_JSON)
                .content(body))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.codigoRastreio").value("LP-RJ2026A"))
            .andExpect(jsonPath("$.status").value("CRIADA"))
            .andExpect(jsonPath("$.atrasada").value(false));
    }

    @Test
    @DisplayName("POST /api/v1/remessas deve retornar 400 ProblemDetail com mapa de erros quando payload for inválido")
    void deveRetornar400ComErrosDeValidacao() throws Exception {
        String bodyInvalido = """
            {
              "codigoRastreio": "",
              "origem": "",
              "destino": "São Paulo - SP",
              "transportadora": "LogiExpress",
              "prazoLimite": null
            }
            """;

        mockMvc.perform(post("/api/v1/remessas")
                .contentType(MediaType.APPLICATION_JSON)
                .content(bodyInvalido))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.detail").value("Erro de validação nos dados enviados."))
            .andExpect(jsonPath("$.errors.codigoRastreio").exists())
            .andExpect(jsonPath("$.errors.origem").exists())
            .andExpect(jsonPath("$.errors.prazoLimite").exists());
    }

    @Test
    @DisplayName("GET /api/v1/remessas deve listar remessas com 200 OK")
    void deveListarRemessas() throws Exception {
        when(remessaRepository.listarTodas()).thenReturn(List.of(criarRemessaExemplo()));

        mockMvc.perform(get("/api/v1/remessas"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[0].codigoRastreio").value("LP-RJ2026A"));
    }

    @Test
    @DisplayName("GET /api/v1/remessas/{id} deve retornar 404 quando remessa não existir")
    void deveRetornar404QuandoIdNaoExiste() throws Exception {
        UUID id = UUID.randomUUID();
        when(remessaRepository.buscarPorId(id)).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/v1/remessas/{id}", id))
            .andExpect(status().isNotFound())
            .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    @DisplayName("GET /api/v1/remessas/rastreio/{codigo} deve retornar 200 OK quando encontrada")
    void deveBuscarPorCodigoDeRastreio() throws Exception {
        Remessa remessa = criarRemessaExemplo();
        when(remessaRepository.buscarPorCodigo(new CodigoRastreio("LP-RJ2026A")))
            .thenReturn(Optional.of(remessa));

        mockMvc.perform(get("/api/v1/remessas/rastreio/lp-rj2026a"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.codigoRastreio").value("LP-RJ2026A"));
    }

    @Test
    @DisplayName("PATCH /api/v1/remessas/{id}/status deve retornar 422 quando transição de status for inválida")
    void deveRetornar422EmTransicaoInvalida() throws Exception {
        UUID id = UUID.randomUUID();
        when(atualizarStatusRemessaUseCase.executar(eq(id), eq(StatusRemessa.ENTREGUE)))
            .thenThrow(new TransicaoStatusInvalidaException(StatusRemessa.CRIADA, StatusRemessa.ENTREGUE));

        mockMvc.perform(patch("/api/v1/remessas/{id}/status", id)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"novoStatus\": \"ENTREGUE\"}"))
            .andExpect(status().isUnprocessableContent())
            .andExpect(jsonPath("$.status").value(422));
    }
}
