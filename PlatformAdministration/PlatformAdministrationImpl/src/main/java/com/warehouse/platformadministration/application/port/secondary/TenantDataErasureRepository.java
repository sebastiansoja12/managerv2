package com.warehouse.platformadministration.application.port.secondary;

import com.warehouse.commonassets.identificator.TenantId;
import com.warehouse.platformadministration.domain.model.TenantDataErasure;

import java.util.Optional;

public interface TenantDataErasureRepository {

    TenantDataErasure save(final TenantDataErasure erasure);

    Optional<TenantDataErasure> findLatest(final TenantId tenantId);
}
