package com.warehouse.organisationstructure.tenant.application.port.secondary;

import java.util.Optional;

import com.warehouse.commonassets.identificator.TenantId;
import com.warehouse.organisationstructure.tenantconfiguration.domain.vo.TenantConfiguration;

public interface TenantConfigurationServicePort {

    Optional<TenantConfiguration> findByTenantId(final TenantId tenantId);

    void save(final TenantId tenantId, final TenantConfiguration configuration);
}
