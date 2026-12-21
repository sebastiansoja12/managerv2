package com.warehouse.tracking.domain.vo;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

import com.warehouse.tracking.domain.enumeration.TrackingProviderId;

public record TrackingIntegrationConfigurationState(UUID configurationId,
                                                    TrackingProviderId provider,
                                                    boolean enabled,
                                                    Map<String, String> values) {

    public TrackingIntegrationConfigurationState {
        values = Collections.unmodifiableMap(new LinkedHashMap<>(values));
    }
}
