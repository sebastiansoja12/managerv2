package com.warehouse.platformadministration.infrastructure.adapter.secondary;

import com.warehouse.commonassets.identificator.TenantId;
import com.warehouse.platformadministration.application.port.secondary.TenantDataErasureRepository;
import com.warehouse.platformadministration.domain.model.TenantDataErasure;
import com.warehouse.platformadministration.infrastructure.adapter.secondary.entity.TenantDataErasureEntity;

import java.util.Optional;

public class TenantDataErasureRepositoryImpl implements TenantDataErasureRepository {

    private final TenantDataErasureReadRepository repository;

    public TenantDataErasureRepositoryImpl(final TenantDataErasureReadRepository repository) {
        this.repository = repository;
    }

    @Override
    public TenantDataErasure save(final TenantDataErasure erasure) {
        return toModel(repository.save(new TenantDataErasureEntity(erasure.id(), erasure.tenantId().value(),
                erasure.requestedBy(), erasure.executedAt(), erasure.usersAnonymized(), erasure.couriersAnonymized(),
                erasure.devicesRetired())));
    }

    @Override
    public Optional<TenantDataErasure> findLatest(final TenantId tenantId) {
        return repository.findFirstByTenantIdOrderByExecutedAtDesc(tenantId.value()).map(this::toModel);
    }

    private TenantDataErasure toModel(final TenantDataErasureEntity entity) {
        return new TenantDataErasure(entity.getId(), TenantId.of(entity.getTenantId()), entity.getRequestedBy(),
                entity.getExecutedAt(), entity.getUsersAnonymized(), entity.getCouriersAnonymized(),
                entity.getDevicesRetired());
    }
}
