package com.warehouse.organisationstructure.tenant.infrastructure.adapter.secondary;

import com.warehouse.commonassets.identificator.TenantId;
import com.warehouse.organisationstructure.tenant.domain.model.Tenant;
import com.warehouse.organisationstructure.tenant.application.port.secondary.TenantRepository;
import com.warehouse.organisationstructure.tenant.infrastructure.adapter.secondary.mapper.TenantMapper;

import java.util.List;
import java.util.Optional;

public class TenantRepositoryImpl implements TenantRepository {

    private final TenantReadRepository repository;

    public TenantRepositoryImpl(final TenantReadRepository repository) {
        this.repository = repository;
    }

    @Override
    public List<Tenant> findAll() {
        return repository.findAll()
                .stream()
                .map(TenantMapper::toModel)
                .toList();
    }

    @Override
    public Optional<Tenant> findById(final TenantId tenantId) {
        return repository.findById(tenantId)
                .map(TenantMapper::toModel);
    }

    @Override
    public Optional<Long> findMaxTenantIdValue() {
        return repository.findMaxTenantIdValue();
    }

    @Override
    public boolean existsById(final TenantId tenantId) {
        return repository.existsById(tenantId);
    }

    @Override
    public void save(final Tenant tenant) {
        repository.save(TenantMapper.toEntity(tenant));
    }
}
