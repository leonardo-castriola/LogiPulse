package com.logipulse.remessas.infrastructure.web;

import com.logipulse.remessas.application.dto.AtualizarStatusRequest;
import com.logipulse.remessas.application.dto.CriarRemessaRequest;
import com.logipulse.remessas.application.dto.RemessaResponse;
import com.logipulse.remessas.application.usecase.AtualizarStatusRemessaUseCase;
import com.logipulse.remessas.application.usecase.CriarRemessaUseCase;
import com.logipulse.remessas.domain.repository.RemessaRepository;
import com.logipulse.remessas.domain.valueobject.CodigoRastreio;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/remessas")
public class RemessaController {

    private final CriarRemessaUseCase criarRemessaUseCase;
    private final AtualizarStatusRemessaUseCase atualizarStatusRemessaUseCase;
    private final RemessaRepository remessaRepository;

    public RemessaController(
        CriarRemessaUseCase criarRemessaUseCase,
        AtualizarStatusRemessaUseCase atualizarStatusRemessaUseCase,
        RemessaRepository remessaRepository
    ) {
        this.criarRemessaUseCase = criarRemessaUseCase;
        this.atualizarStatusRemessaUseCase = atualizarStatusRemessaUseCase;
        this.remessaRepository = remessaRepository;
    }

    @PostMapping
    public ResponseEntity<RemessaResponse> criar(@Valid @RequestBody CriarRemessaRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(criarRemessaUseCase.executar(request));
    }

    @GetMapping
    public ResponseEntity<List<RemessaResponse>> listar() {
        List<RemessaResponse> resposta = remessaRepository.listarTodas().stream()
            .map(RemessaResponse::fromDomain)
            .toList();
        return ResponseEntity.ok(resposta);
    }

    @GetMapping("/{id}")
    public ResponseEntity<RemessaResponse> buscarPorId(@PathVariable UUID id) {
        return remessaRepository.buscarPorId(id)
            .map(RemessaResponse::fromDomain)
            .map(ResponseEntity::ok)
            .orElseThrow(() -> new NoSuchElementException("Remessa não encontrada: " + id));
    }

    @GetMapping("/rastreio/{codigo}")
    public ResponseEntity<RemessaResponse> buscarPorCodigo(@PathVariable String codigo) {
        CodigoRastreio codigoRastreio = new CodigoRastreio(codigo);
        return remessaRepository.buscarPorCodigo(codigoRastreio)
            .map(RemessaResponse::fromDomain)
            .map(ResponseEntity::ok)
            .orElseThrow(() -> new NoSuchElementException("Remessa não encontrada para o código: " + codigoRastreio.valor()));
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<RemessaResponse> atualizarStatus(
        @PathVariable UUID id,
        @Valid @RequestBody AtualizarStatusRequest request
    ) {
        return ResponseEntity.ok(atualizarStatusRemessaUseCase.executar(id, request.novoStatus()));
    }
}
