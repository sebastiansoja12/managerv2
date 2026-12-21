package com.warehouse.tracking.domain.model;

import java.util.Map;
import java.util.UUID;

import com.warehouse.tracking.domain.enumeration.TrackingProviderId;

public class TrackingIntegrationConfigurationFactory {

    public TrackingIntegrationConfiguration create(final TrackingProviderId provider,
                                                   final boolean enabled,
                                                   final Map<String, String> values) {
        return TrackingIntegrationConfiguration.configure(UUID.randomUUID(), provider, enabled, values);
    }
}
