package com.logipulse.gateway.web;

import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;

@RestController
@RequestMapping("/fallback")
public class FallbackController {

    @RequestMapping("/remessas")
    public ResponseEntity<ProblemDetail> remessasFallback() {
        return buildUnavailable("remessas-service");
    }

    @RequestMapping("/sla")
    public ResponseEntity<ProblemDetail> slaFallback() {
        return buildUnavailable("sla-notificacoes-service");
    }

    private ResponseEntity<ProblemDetail> buildUnavailable(String serviceName) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(
            HttpStatus.SERVICE_UNAVAILABLE,
            "Serviço " + serviceName + " temporariamente indisponível. Tente novamente em instantes."
        );
        problem.setTitle("Service Unavailable");
        problem.setProperty("service", serviceName);
        problem.setProperty("timestamp", Instant.now());
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(problem);
    }
}
