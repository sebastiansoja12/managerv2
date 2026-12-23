package com.warehouse.infrastructure.event;

import java.time.Instant;

import com.warehouse.commonassets.identificator.TenantId;
import com.warehouse.infrastructure.dto.GeocodingConfigurationCreateDto;

public record OperatorGeocodingConfigurationCreateEvent(
        TenantId operatorId,
        GeocodingConfigurationCreateDto configuration,
        Instant timestamp
) {
}
