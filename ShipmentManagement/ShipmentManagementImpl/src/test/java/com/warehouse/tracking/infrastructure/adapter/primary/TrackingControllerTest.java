package com.warehouse.tracking.infrastructure.adapter.primary;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.warehouse.tracking.application.port.primary.TrackingPortImpl;
import com.warehouse.tracking.application.port.secondary.TrackingIntegrationRepository;
import com.warehouse.tracking.application.port.secondary.TrackingProviderServicePort;
import com.warehouse.tracking.application.port.secondary.TrackingTokenServicePort;
import com.warehouse.tracking.application.service.TrackingIntegrationService;
import com.warehouse.tracking.application.service.TrackingProviderRegistry;
import com.warehouse.tracking.domain.enumeration.TrackingProviderId;
import com.warehouse.tracking.domain.model.ExternalTrackingResult;
import com.warehouse.tracking.domain.model.TrackingEvent;
import com.warehouse.tracking.domain.model.TrackingIntegrationConfigurationFactory;
import com.warehouse.tracking.domain.model.TrackingIntegrationDefinition;
import com.warehouse.tracking.infrastructure.adapter.primary.api.ExternalTrackingApiResponse;
import com.warehouse.tracking.infrastructure.adapter.primary.api.TrackingIntegrationApiResponse;
import com.warehouse.tracking.infrastructure.adapter.primary.api.TrackingSearchApiRequest;

class TrackingControllerTest {

    private final TrackingProviderServicePort provider = mock(TrackingProviderServicePort.class);
    private final TrackingIntegrationRepository repository = mock(TrackingIntegrationRepository.class);
    private final TrackingTokenServicePort tokenService = mock(TrackingTokenServicePort.class);

    private TrackingController controller;

    @BeforeEach
    void setUp() {
        when(provider.providerId()).thenReturn(TrackingProviderId.INPOST);
        final TrackingProviderRegistry registry = new TrackingProviderRegistry(List.of(provider));
        final TrackingIntegrationService integrationService = new TrackingIntegrationService(
                repository, tokenService, registry, new TrackingIntegrationConfigurationFactory());
        controller = new TrackingController(new TrackingPortImpl(registry, integrationService));
    }

    @Test
    void shouldDelegateExternalSearchAndMapProviderIndependentResponse() {
        final OffsetDateTime timestamp = OffsetDateTime.parse("2026-08-12T10:00:00Z");
        final ExternalTrackingResult result = new ExternalTrackingResult(
                TrackingProviderId.INPOST, "TRACK123456", "Accepted", timestamp,
                List.of(new TrackingEvent(timestamp, "Accepted", null, "ACCEPTED", null)),
                null, null, null, null, null, null);
        when(provider.isAvailable()).thenReturn(true);
        when(provider.track(List.of("TRACK123456"))).thenReturn(List.of(result));

        final List<ExternalTrackingApiResponse> response = controller.search(
                new TrackingSearchApiRequest(TrackingProviderId.INPOST, List.of("TRACK123456"))).getBody();

        assertEquals(1, response.size());
        assertEquals("ACCEPTED", response.get(0).events().get(0).eventCode());
        verify(provider).track(List.of("TRACK123456"));
    }

    @Test
    void shouldListUnconfiguredIntegrationWithoutASecret() {
        when(provider.integrationDefinition()).thenReturn(
                new TrackingIntegrationDefinition(TrackingProviderId.INPOST, "InPost", List.of()));
        when(repository.findByProvider(TrackingProviderId.INPOST)).thenReturn(Optional.empty());

        final List<TrackingIntegrationApiResponse> response = controller.integrations().getBody();

        assertEquals(1, response.size());
        assertFalse(response.get(0).configured());
        assertEquals(Map.of(), response.get(0).values());
    }
}
