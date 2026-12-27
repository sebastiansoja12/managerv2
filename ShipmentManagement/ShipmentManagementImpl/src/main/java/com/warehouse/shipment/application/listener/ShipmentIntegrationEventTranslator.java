package com.warehouse.shipment.application.listener;

import com.warehouse.commonassets.repository.TenantContextProvider;
import com.warehouse.eventoutbox.integration.annotation.IntegrationEventTranslation;
import com.warehouse.eventoutbox.integration.model.IntegrationEvent;
import com.warehouse.shipment.api.event.*;
import com.warehouse.shipment.api.event.snapshot.PartySnapshot;
import com.warehouse.shipment.api.event.snapshot.ShipmentEventData;
import com.warehouse.shipment.application.port.secondary.ShipmentConfigurationPort;
import com.warehouse.shipment.application.port.secondary.ShipmentEventDataMapperPort;
import com.warehouse.shipment.domain.event.*;
import com.warehouse.shipment.domain.vo.ShipmentSnapshot;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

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
                event.getDerivedDestinationDepartmentId().orElse(null));
    }

    @IntegrationEventTranslation
    public ShipmentAcceptedAtDepartmentIntegrationEvent translate(final ShipmentAcceptedAtDepartment event) {
        return new ShipmentAcceptedAtDepartmentIntegrationEvent(shipmentEventDataMapper.map(event.getSnapshot()),
                event.getSupplierCode());
    }

    @IntegrationEventTranslation
    public ShipmentStatusChangedIntegrationEvent translate(final ShipmentStatusChanged event) {
        return new ShipmentStatusChangedIntegrationEvent(shipmentEventDataMapper.map(event.getSnapshot()), null);
    }

    @IntegrationEventTranslation
    public List<IntegrationEvent> translate(final ShipmentTypeChanged event) {
        return event.getPreviousSnapshot()
                .filter(previousSnapshot -> previousSnapshot.shipmentStatus() != event.getSnapshot().shipmentStatus())
                .<List<IntegrationEvent>>map(previousSnapshot -> List.of(
                        new ShipmentStatusChangedIntegrationEvent(shipmentEventDataMapper.map(event.getSnapshot()), null)))
                .orElseGet(List::of);
    }

    @IntegrationEventTranslation
    public List<IntegrationEvent> translate(final ShipmentDestinationChanged event) {
        return List.of(
                new ShipmentStatusChangedIntegrationEvent(shipmentEventDataMapper.map(event.getSnapshot()), null),
                new ShipmentDestinationChangedIntegrationEvent(shipmentEventDataMapper.map(event.getSnapshot()),
                        event.getDestinationDepartmentId().orElse(null)));
    }

    @IntegrationEventTranslation
    public List<IntegrationEvent> translate(final ShipmentCanceled event) {
        return List.of(
                new ShipmentStatusChangedIntegrationEvent(shipmentEventDataMapper.map(event.getSnapshot()), null),
                new ShipmentCanceledIntegrationEvent(shipmentEventDataMapper.map(event.getSnapshot()),
                        event.getPreviousSnapshot().map(ShipmentSnapshot::shipmentStatus).orElse(null)));
    }

    @IntegrationEventTranslation
    public List<IntegrationEvent> translate(final ShipmentDelivered event) {
        return List.of(
                new ShipmentStatusChangedIntegrationEvent(shipmentEventDataMapper.map(event.getSnapshot()), null),
                new ShipmentDeliveredIntegrationEvent(shipmentEventDataMapper.map(event.getSnapshot()),
                        shipmentEventDataMapper.map(event.getHandoverReceipt())));
    }

    @IntegrationEventTranslation
    public List<IntegrationEvent> translate(final ShipmentHandedOver event) {
        return List.of(
                new ShipmentStatusChangedIntegrationEvent(shipmentEventDataMapper.map(event.getSnapshot()), null),
                new ShipmentHandedOverIntegrationEvent(event.shipmentId(), event.getSignatureId(),
                        shipmentEventDataMapper.map(event.getHandoverReceipt()), event.getTimestamp()));
    }

    @IntegrationEventTranslation
    public List<IntegrationEvent> translate(final ShipmentSentOutForDelivery event) {
        final ShipmentEventData shipmentEventData = shipmentEventDataMapper.map(event.getSnapshot());
        final List<IntegrationEvent> integrationEvents = new ArrayList<>(List.of(
                new ShipmentStatusChangedIntegrationEvent(shipmentEventData, null),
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
