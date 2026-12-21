package com.warehouse.tracking.application.port.primary;

import java.util.List;

import com.warehouse.tracking.application.port.primary.command.TrackingIntegrationCommand;
import com.warehouse.tracking.application.port.primary.result.TrackingIntegrationResult;
import com.warehouse.tracking.application.service.TrackingIntegrationService;
import com.warehouse.tracking.application.service.TrackingProviderRegistry;
import com.warehouse.tracking.domain.enumeration.TrackingProviderId;
import com.warehouse.tracking.domain.model.ExternalTrackingResult;

public class TrackingPortImpl implements TrackingPort {

    private final TrackingProviderRegistry providerRegistry;
    private final TrackingIntegrationService integrationService;

    public TrackingPortImpl(final TrackingProviderRegistry providerRegistry,
                            final TrackingIntegrationService integrationService) {
        this.providerRegistry = providerRegistry;
        this.integrationService = integrationService;
    }

    @Override
    public List<TrackingProviderId> availableProviders() {
        return providerRegistry.availableProviders();
    }

    @Override
    public List<ExternalTrackingResult> track(final TrackingProviderId providerId,
                                              final List<String> trackingNumbers) {
        return providerRegistry.track(providerId, trackingNumbers);
    }

    @Override
    public List<TrackingIntegrationResult> integrations() {
        return providerRegistry.integrationDefinitions().stream()
                .map(definition -> new TrackingIntegrationResult(definition,
                        integrationService.find(definition.provider()).orElse(null)))
                .toList();
    }

    @Override
    public TrackingIntegrationResult integration(final TrackingProviderId providerId) {
        return new TrackingIntegrationResult(providerRegistry.integrationDefinition(providerId),
                integrationService.find(providerId).orElse(null));
    }

    @Override
    public void saveIntegration(final TrackingIntegrationCommand command) {
        integrationService.save(command.providerId(), command.enabled(), command.values());
    }

    @Override
    public void testIntegration(final TrackingIntegrationCommand command) {
        integrationService.testConnection(command.providerId(), command.values());
    }
}
