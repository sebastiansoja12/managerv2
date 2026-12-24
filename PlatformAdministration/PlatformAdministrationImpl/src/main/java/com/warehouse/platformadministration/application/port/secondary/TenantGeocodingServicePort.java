package com.warehouse.platformadministration.application.port.secondary;

import com.warehouse.platformadministration.domain.vo.TenantScope;

public interface TenantGeocodingServicePort {

    boolean hasEnabledConfiguration(final TenantScope tenantScope);
}
