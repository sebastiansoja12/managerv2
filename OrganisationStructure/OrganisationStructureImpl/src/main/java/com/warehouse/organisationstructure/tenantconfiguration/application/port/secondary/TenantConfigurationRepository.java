package com.warehouse.organisationstructure.tenantconfiguration.application.port.secondary;

import com.warehouse.commonassets.identificator.TenantId;
import com.warehouse.organisationstructure.tenantconfiguration.domain.vo.TenantConfiguration;

import java.util.Optional;

public interface TenantConfigurationRepository {

    Optional<TenantConfiguration> findByTenantId(final TenantId tenantId);

    TenantConfiguration save(final TenantId tenantId, final TenantConfiguration configuration);
}
