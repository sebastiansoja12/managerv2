package com.warehouse.shipment.application.listener;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import com.warehouse.commonassets.repository.TenantContextProvider;
import com.warehouse.eventoutbox.integration.annotation.IntegrationEventTranslation;
import com.warehouse.eventoutbox.integration.model.IntegrationEvent;
import com.warehouse.shipment.api.event.ShipmentHandedOverIntegrationEvent;
import com.warehouse.shipment.api.event.HandoverTokenRequestedIntegrationEvent;
import com.warehouse.shipment.api.event.ShipmentCanceledIntegrationEvent;
import com.warehouse.shipment.api.event.ShipmentCreatedIntegrationEvent;
import com.warehouse.shipment.api.event.ShipmentDeliveredIntegrationEvent;
import com.warehouse.shipment.api.event.ShipmentDestinationChangedIntegrationEvent;
import com.warehouse.shipment.api.event.ShipmentExceptionReportedIntegrationEvent;
import com.warehouse.shipment.api.event.ShipmentOutForDeliveryIntegrationEvent;
import com.warehouse.shipment.api.event.ShipmentStatusChangedIntegrationEvent;
import com.warehouse.shipment.api.event.snapshot.PartySnapshot;
import com.warehouse.shipment.api.event.snapshot.ShipmentEventData;
import com.warehouse.shipment.application.port.secondary.ShipmentConfigurationPort;
import com.warehouse.shipment.application.port.secondary.ShipmentEventDataMapperPort;
import com.warehouse.shipment.domain.event.ShipmentHandedOver;
import com.warehouse.shipment.domain.event.ShipmentCanceled;
import com.warehouse.shipment.domain.event.ShipmentCreated;
import com.warehouse.shipment.domain.event.ShipmentDelivered;
import com.warehouse.shipment.domain.event.ShipmentDestinationChanged;
import com.warehouse.shipment.domain.event.ShipmentExceptionReported;
import com.warehouse.shipment.domain.event.ShipmentSentOutForDelivery;
import com.warehouse.shipment.domain.event.ShipmentStatusChanged;
import com.warehouse.shipment.domain.event.ShipmentTypeChanged;
import com.warehouse.shipment.domain.vo.ShipmentDerivation;
import com.warehouse.shipment.domain.vo.ShipmentSnapshot;

@Component
public class ShipmentIntegrationEventTranslator {

    private static final Logger log = LoggerFactory.getLogger(ShipmentIntegrationEventTranslator.class);

    private final ShipmentEventDataMapperPort shipmentEventDataMapper;

    private final ShipmentConfigurationPort shipmentConfigurationPort;
    private final TenantContextProvider tenantContextProvider;

    public ShipmentIntegrationEventTranslator(final ShipmentEventDataMapperPort shipmentEventDataMapper,
                                              final ShipmentConfigurationPort shipmentConfigurationPort,
                                              final TenantContextProvider tenantContextProvider) {
        this.shipmentEventDataMapper = shipmentEventDataMapper;
        this.shipmentConfigurationPort = shipmentConfigurationPort;
        this.tenantContextProvider = tenantContextProvider;
    }

    @IntegrationEventTranslation
    public ShipmentCreatedIntegrationEvent translate(final ShipmentCreated event) {
        return new ShipmentCreatedIntegrationEvent(shipmentEventDataMapper.map(event.getSnapshot()),
                event.getDeliveryPlan().map(shipmentEventDataMapper::map).orElse(null),
                event.getDerivation().map(ShipmentDerivation::destinationDepartmentId).orElse(null));
    }

    @IntegrationEventTranslation
    public ShipmentStatusChangedIntegrationEvent translate(final ShipmentStatusChanged event) {
        return new ShipmentStatusChangedIntegrationEvent(shipmentEventDataMapper.map(event.getSnapshot()));
    }

    @IntegrationEventTranslation
    public ShipmentExceptionReportedIntegrationEvent translate(final ShipmentExceptionReported event) {
        return new ShipmentExceptionReportedIntegrationEvent(shipmentEventDataMapper.map(event.getSnapshot()),
                event.getExceptionType());
    }

    @IntegrationEventTranslation
    public List<IntegrationEvent> translate(final ShipmentTypeChanged event) {
        return event.getPreviousSnapshot()
                .filter(previousSnapshot -> previousSnapshot.shipmentStatus() != event.getSnapshot().shipmentStatus())
                .<List<IntegrationEvent>>map(previousSnapshot -> List.of(
                        new ShipmentStatusChangedIntegrationEvent(shipmentEventDataMapper.map(event.getSnapshot()))))
                .orElseGet(List::of);
    }

    @IntegrationEventTranslation
    public List<IntegrationEvent> translate(final ShipmentDestinationChanged event) {
        return List.of(
                new ShipmentStatusChangedIntegrationEvent(shipmentEventDataMapper.map(event.getSnapshot())),
                new ShipmentDestinationChangedIntegrationEvent(shipmentEventDataMapper.map(event.getSnapshot()),
                        event.getDestinationDepartmentId()));
    }

    @IntegrationEventTranslation
    public List<IntegrationEvent> translate(final ShipmentCanceled event) {
        return List.of(
                new ShipmentStatusChangedIntegrationEvent(shipmentEventDataMapper.map(event.getSnapshot())),
                new ShipmentCanceledIntegrationEvent(shipmentEventDataMapper.map(event.getSnapshot()),
                        event.getPreviousSnapshot().map(ShipmentSnapshot::shipmentStatus).orElse(null)));
    }

    @IntegrationEventTranslation
    public List<IntegrationEvent> translate(final ShipmentDelivered event) {
        return List.of(
                new ShipmentStatusChangedIntegrationEvent(shipmentEventDataMapper.map(event.getSnapshot())),
                new ShipmentDeliveredIntegrationEvent(shipmentEventDataMapper.map(event.getSnapshot()),
                        shipmentEventDataMapper.map(event.getHandoverReceipt())));
    }

    @IntegrationEventTranslation
    public List<IntegrationEvent> translate(final ShipmentHandedOver event) {
        return List.of(
                new ShipmentStatusChangedIntegrationEvent(shipmentEventDataMapper.map(event.getSnapshot())),
                new ShipmentHandedOverIntegrationEvent(event.shipmentId(), event.getSignatureId(),
                        shipmentEventDataMapper.map(event.getHandoverReceipt()), event.getTimestamp()));
    }

    @IntegrationEventTranslation
    public List<IntegrationEvent> translate(final ShipmentSentOutForDelivery event) {
        final ShipmentEventData shipmentEventData = shipmentEventDataMapper.map(event.getSnapshot());
        final List<IntegrationEvent> integrationEvents = new ArrayList<>(List.of(
                new ShipmentStatusChangedIntegrationEvent(shipmentEventData),
                new ShipmentOutForDeliveryIntegrationEvent(shipmentEventData)));
        try {
            final PartySnapshot recipient = shipmentEventData.recipient();
            if (shipmentConfigurationPort.getCurrentTenantShipmentConfiguration().handoverTokenRequired()
                    && recipient.email() != null && !recipient.email().isBlank()) {
                integrationEvents.add(new HandoverTokenRequestedIntegrationEvent(UUID.randomUUID(),
                        shipmentEventData.shipmentId(), shipmentEventData.trackingNumber(),
                        tenantContextProvider.currentTenantId(), recipient.email(), recipient.firstName(),
                        recipient.countryCode(), event.getTimestamp()));
            }
        } catch (final RuntimeException exception) {
            log.warn("Handover token request for shipment {} was not published: {}",
                    shipmentEventData.shipmentId().getValue(), exception.getClass().getName());
        }
        return integrationEvents;
    }
}
