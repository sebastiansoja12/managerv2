package com.warehouse.pickuppoint.infrastructure.adapter.secondary;

import com.warehouse.commonassets.enumeration.Feature;
import com.warehouse.organisationstructure.api.TenantConfigurationApiService;
import com.warehouse.pickuppoint.application.port.secondary.TenantFeatureServicePort;

import java.util.Set;

public class TenantFeatureServiceAdapter implements TenantFeatureServicePort {

    private final TenantConfigurationApiService tenantConfigurationApiService;

    public TenantFeatureServiceAdapter(final TenantConfigurationApiService tenantConfigurationApiService) {
        this.tenantConfigurationApiService = tenantConfigurationApiService;
    }

    @Override
    public Set<Feature> currentFeatures() {
        return tenantConfigurationApiService.getCurrentFeatures();
    }
}
