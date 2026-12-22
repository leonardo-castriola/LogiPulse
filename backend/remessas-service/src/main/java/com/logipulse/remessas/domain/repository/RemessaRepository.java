package com.logipulse.remessas.domain.repository;

import com.logipulse.remessas.domain.model.Remessa;
import com.logipulse.remessas.domain.valueobject.CodigoRastreio;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface RemessaRepository {
    Remessa salvar(Remessa remessa);
    Optional<Remessa> buscarPorId(UUID id);
    Optional<Remessa> buscarPorCodigo(CodigoRastreio codigoRastreio);
    List<Remessa> listarTodas();
    boolean existePorCodigo(CodigoRastreio codigoRastreio);
}