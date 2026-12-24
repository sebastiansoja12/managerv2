package com.warehouse.platformadministration.infrastructure.adapter.secondary;

import com.warehouse.infrastructure.GeocodingApiService;
import com.warehouse.platformadministration.application.port.secondary.TenantGeocodingServicePort;
import com.warehouse.platformadministration.domain.vo.TenantScope;

public class TenantGeocodingServiceAdapter implements TenantGeocodingServicePort {

    private final GeocodingApiService geocodingApiService;

    private final TenantScopeExecutor tenantScopeExecutor;

    public TenantGeocodingServiceAdapter(final GeocodingApiService geocodingApiService,
                                           final TenantScopeExecutor tenantScopeExecutor) {
        this.geocodingApiService = geocodingApiService;
        this.tenantScopeExecutor = tenantScopeExecutor;
    }

    @Override
    public boolean hasEnabledConfiguration(final TenantScope tenantScope) {
        return tenantScopeExecutor.execute(tenantScope, geocodingApiService::hasEnabledConfiguration);
    }
}
