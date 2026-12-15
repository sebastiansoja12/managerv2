package com.warehouse.tracking.application.port.primary;

import java.util.List;

import com.warehouse.tracking.application.port.primary.command.TrackingIntegrationCommand;
import com.warehouse.tracking.application.port.primary.result.TrackingIntegrationResult;
import com.warehouse.tracking.domain.enumeration.TrackingProviderId;
import com.warehouse.tracking.domain.model.ExternalTrackingResult;

public interface TrackingPort {

    List<TrackingProviderId> availableProviders();

    List<ExternalTrackingResult> track(TrackingProviderId providerId, List<String> trackingNumbers);

    List<TrackingIntegrationResult> integrations();

    TrackingIntegrationResult integration(TrackingProviderId providerId);

    void saveIntegration(TrackingIntegrationCommand command);

    void testIntegration(TrackingIntegrationCommand command);
}
