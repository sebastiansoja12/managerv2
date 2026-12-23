package com.warehouse.organisationstructure.tenant.infrastructure.adapter.secondary;

import java.util.Optional;

import com.warehouse.commonassets.identificator.TenantId;
import com.warehouse.organisationstructure.tenant.application.port.secondary.TenantConfigurationServicePort;
import com.warehouse.organisationstructure.tenantconfiguration.domain.vo.TenantConfiguration;
import com.warehouse.organisationstructure.tenantconfiguration.application.service.TenantConfigurationService;

public class TenantConfigurationServiceAdapter implements TenantConfigurationServicePort {

    private final TenantConfigurationService tenantConfigurationService;

    public TenantConfigurationServiceAdapter(final TenantConfigurationService tenantConfigurationService) {
        this.tenantConfigurationService = tenantConfigurationService;
    }

    @Override
    public Optional<TenantConfiguration> findByTenantId(final TenantId tenantId) {
        return tenantConfigurationService.getByTenantId(tenantId);
    }

    @Override
    public void save(final TenantId tenantId, final TenantConfiguration configuration) {
        tenantConfigurationService.create(tenantId, configuration);
    }
}
