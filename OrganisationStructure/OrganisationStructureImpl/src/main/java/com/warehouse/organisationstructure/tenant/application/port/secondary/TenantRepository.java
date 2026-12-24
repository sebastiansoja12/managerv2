package com.warehouse.organisationstructure.tenant.application.port.secondary;

import com.warehouse.commonassets.identificator.TenantId;
import com.warehouse.organisationstructure.tenant.domain.model.Tenant;

import java.util.List;
import java.util.Optional;

public interface TenantRepository {
    List<Tenant> findAll();
    Optional<Tenant> findById(final TenantId tenantId);
    Optional<Long> findMaxTenantIdValue();
    boolean existsById(final TenantId tenantId);
    void save(final Tenant tenant);
}
