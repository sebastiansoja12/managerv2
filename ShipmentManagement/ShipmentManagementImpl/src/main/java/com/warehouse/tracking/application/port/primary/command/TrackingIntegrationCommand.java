package com.warehouse.tracking.application.port.primary.command;

import java.util.Map;

import com.warehouse.tracking.domain.enumeration.TrackingProviderId;

public record TrackingIntegrationCommand(TrackingProviderId providerId, boolean enabled, Map<String, String> values) {
}
