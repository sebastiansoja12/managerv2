package com.warehouse.auth.configuration.access;

import com.warehouse.commonassets.enumeration.Feature;
import com.warehouse.organisationstructure.api.TenantConfigurationApiService;
import org.springframework.stereotype.Component;

@Component("tenantFeaturePolicy")
public class TenantFeaturePolicy {

    private final TenantConfigurationApiService tenantConfigurationApiService;

    public TenantFeaturePolicy(final TenantConfigurationApiService tenantConfigurationApiService) {
        this.tenantConfigurationApiService = tenantConfigurationApiService;
    }

    public boolean isEnabled(final String feature) {
        return tenantConfigurationApiService.getCurrentFeatures().contains(Feature.valueOf(feature));
    }
}
