package com.logipulse.remessas.infrastructure.persistence;

import com.logipulse.remessas.domain.model.Remessa;
import com.logipulse.remessas.domain.repository.RemessaRepository;
import com.logipulse.remessas.domain.valueobject.CodigoRastreio;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public class RemessaRepositoryImpl implements RemessaRepository {

    private final SpringDataRemessaRepository jpaRepository;

    public RemessaRepositoryImpl(SpringDataRemessaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public Remessa salvar(Remessa remessa) {
        RemessaEntity entity = RemessaPersistenceMapper.toEntity(remessa);
        return RemessaPersistenceMapper.toDomain(jpaRepository.save(entity));
    }

    @Override
    public Optional<Remessa> buscarPorId(UUID id) {
        return jpaRepository.findById(id).map(RemessaPersistenceMapper::toDomain);
    }

    @Override
    public Optional<Remessa> buscarPorCodigo(CodigoRastreio codigoRastreio) {
        return jpaRepository.findByCodigoRastreio(codigoRastreio.valor())
            .map(RemessaPersistenceMapper::toDomain);
    }

    @Override
    public List<Remessa> listarTodas() {
        return jpaRepository.findAll().stream()
            .map(RemessaPersistenceMapper::toDomain)
            .toList();
    }

    @Override
    public boolean existePorCodigo(CodigoRastreio codigoRastreio) {
        return jpaRepository.existsByCodigoRastreio(codigoRastreio.valor());
    }
}