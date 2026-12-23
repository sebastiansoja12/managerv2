package com.warehouse.organisationstructure.tenantconfiguration.application.service;

import com.warehouse.commonassets.identificator.TenantId;
import com.warehouse.organisationstructure.tenantconfiguration.domain.vo.TenantConfiguration;
import com.warehouse.organisationstructure.tenantconfiguration.application.port.secondary.TenantConfigurationRepository;

import java.util.Optional;

public class TenantConfigurationServiceImpl implements TenantConfigurationService {

    private final TenantConfigurationRepository tenantConfigurationRepository;

    public TenantConfigurationServiceImpl(final TenantConfigurationRepository tenantConfigurationRepository) {
        this.tenantConfigurationRepository = tenantConfigurationRepository;
    }

    @Override
    public Optional<TenantConfiguration> getByTenantId(final TenantId tenantId) {
        return tenantConfigurationRepository.findByTenantId(tenantId);
    }

    @Override
    public TenantConfiguration create(final TenantId tenantId, final TenantConfiguration configuration) {
        return tenantConfigurationRepository.save(tenantId, configuration);
    }
}
