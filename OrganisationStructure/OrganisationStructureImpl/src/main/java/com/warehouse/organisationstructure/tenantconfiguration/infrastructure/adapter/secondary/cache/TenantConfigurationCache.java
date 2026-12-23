package com.warehouse.organisationstructure.tenantconfiguration.infrastructure.adapter.secondary.cache;

import com.warehouse.commonassets.identificator.TenantId;
import com.warehouse.organisationstructure.tenantconfiguration.domain.vo.TenantConfiguration;

import java.util.Optional;

public interface TenantConfigurationCache {

    Optional<TenantConfiguration> find(final TenantId tenantId);

    void put(final TenantId tenantId, final TenantConfiguration configuration);

    void evict(final TenantId tenantId);
}
