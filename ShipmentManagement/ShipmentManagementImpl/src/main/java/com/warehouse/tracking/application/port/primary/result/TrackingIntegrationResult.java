package com.warehouse.tracking.application.port.primary.result;

import com.warehouse.tracking.domain.model.TrackingIntegrationConfiguration;
import com.warehouse.tracking.domain.model.TrackingIntegrationDefinition;

public record TrackingIntegrationResult(TrackingIntegrationDefinition definition,
                                        TrackingIntegrationConfiguration configuration) {
}
