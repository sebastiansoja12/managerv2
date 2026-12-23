package com.warehouse.organisationstructure.tenantconfiguration.infrastructure.adapter.secondary.cache;

import com.warehouse.commonassets.identificator.TenantId;
import com.warehouse.organisationstructure.tenantconfiguration.domain.vo.TenantConfiguration;

import java.util.Optional;

public class NoOpTenantConfigurationCache implements TenantConfigurationCache {

    @Override
    public Optional<TenantConfiguration> find(final TenantId tenantId) {
        return Optional.empty();
    }

    @Override
    public void put(final TenantId tenantId, final TenantConfiguration configuration) {
    }

    @Override
    public void evict(final TenantId tenantId) {
    }
}
