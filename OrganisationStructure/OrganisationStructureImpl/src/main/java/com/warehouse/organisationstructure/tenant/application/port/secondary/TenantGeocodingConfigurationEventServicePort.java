package com.warehouse.organisationstructure.tenant.application.port.secondary;

import java.time.Instant;

import com.warehouse.organisationstructure.tenant.domain.vo.TenantSnapshot;

public interface TenantGeocodingConfigurationEventServicePort {
    void publishTenantCreated(final TenantSnapshot snapshot, final Instant timestamp);
}
