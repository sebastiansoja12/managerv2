package com.warehouse.platformadministration.infrastructure.adapter.secondary;

import com.warehouse.eventoutbox.system.SystemVariableKey;
import com.warehouse.platformadministration.application.port.secondary.SystemVariableRepository;
import com.warehouse.platformadministration.domain.model.SystemVariable;
import com.warehouse.platformadministration.infrastructure.adapter.secondary.mapper.SystemVariableEntityMapper;

import java.util.List;
import java.util.Optional;

public class SystemVariableRepositoryImpl implements SystemVariableRepository {

    private final PlatformSystemVariableReadRepository repository;

    public SystemVariableRepositoryImpl(final PlatformSystemVariableReadRepository repository) {
        this.repository = repository;
    }

    @Override
    public List<SystemVariable> findAll() {
        return repository.findAll().stream().map(SystemVariableEntityMapper::toModel).toList();
    }

    @Override
    public Optional<SystemVariable> find(final SystemVariableKey key) {
        return repository.findById(key).map(SystemVariableEntityMapper::toModel);
    }

    @Override
    public SystemVariable save(final SystemVariable systemVariable) {
        return SystemVariableEntityMapper.toModel(repository.save(SystemVariableEntityMapper.toEntity(systemVariable)));
    }
}
