package com.logipulse.remessas.application.usecase;

import com.logipulse.remessas.application.dto.CriarRemessaRequest;
import com.logipulse.remessas.application.dto.RemessaResponse;
import com.logipulse.remessas.domain.model.Remessa;
import com.logipulse.remessas.domain.repository.RemessaRepository;
import com.logipulse.remessas.domain.valueobject.CodigoRastreio;

public class CriarRemessaUseCase {

    private final RemessaRepository remessaRepository;

    public CriarRemessaUseCase(RemessaRepository remessaRepository) {
        this.remessaRepository = remessaRepository;
    }

    public RemessaResponse executar(CriarRemessaRequest request) {
        CodigoRastreio codigo = new CodigoRastreio(request.codigoRastreio());

        if (remessaRepository.existePorCodigo(codigo)) {
            throw new IllegalArgumentException(
                "Já existe uma remessa cadastrada com o código: " + codigo.valor()
            );
        }

        Remessa novaRemessa = Remessa.criar(
            codigo,
            request.origem(),
            request.destino(),
            request.transportadora(),
            request.prazoLimite()
        );

        Remessa salva = remessaRepository.salvar(novaRemessa);
        return RemessaResponse.fromDomain(salva);
    }
}