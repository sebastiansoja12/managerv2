package com.warehouse.organisationstructure.tenantconfiguration.application.service;

import com.warehouse.commonassets.identificator.TenantId;
import com.warehouse.organisationstructure.tenantconfiguration.domain.vo.TenantConfiguration;

import java.util.Optional;

public interface TenantConfigurationService {

    Optional<TenantConfiguration> getByTenantId(final TenantId tenantId);

    TenantConfiguration create(final TenantId tenantId, final TenantConfiguration configuration);
}
