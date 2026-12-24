package com.warehouse.infrastructure.event;

import java.time.Instant;

import com.warehouse.commonassets.identificator.TenantId;
import com.warehouse.infrastructure.dto.GeocodingConfigurationCreateDto;

public record TenantGeocodingConfigurationCreateEvent(
        TenantId tenantId,
        GeocodingConfigurationCreateDto configuration,
        Instant timestamp
) {
}
