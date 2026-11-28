package com.warehouse.shipment.infrastructure.adapter.primary.kafka;

import com.warehouse.commonassets.context.OperatorContext;
import com.warehouse.commonassets.identificator.TrackingNumber;
import com.warehouse.eventoutbox.integration.annotation.IntegrationEventListener;
import com.warehouse.reroute.api.event.ShipmentRerouteRequestedIntegrationEvent;
import com.warehouse.shipment.application.port.primary.ShipmentPort;
import com.warehouse.shipment.domain.exception.ShipmentModificationException;
import com.warehouse.shipment.domain.exception.ShipmentRequestRejectedException;
import com.warehouse.shipment.domain.vo.ShipmentOwnerContext;
import com.warehouse.shipment.infrastructure.adapter.primary.kafka.mapper.ShipmentRerouteEventMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class ShipmentRerouteIntegrationListener {

    private static final Logger log = LoggerFactory.getLogger(ShipmentRerouteIntegrationListener.class);

    private final ShipmentPort shipmentPort;

    private final OperatorContext operatorContext;

    private final ShipmentRerouteEventMapper mapper;

    public ShipmentRerouteIntegrationListener(final ShipmentPort shipmentPort,
                                              final OperatorContext operatorContext) {
        this.shipmentPort = shipmentPort;
        this.operatorContext = operatorContext;
        this.mapper = new ShipmentRerouteEventMapper();
    }

    @IntegrationEventListener(group = "manager-shipment-reroute")
    public void handle(final ShipmentRerouteRequestedIntegrationEvent event) {
        final TrackingNumber trackingNumber = mapper.mapTrackingNumber(event);
        final ShipmentOwnerContext context = this.shipmentPort.findContext(trackingNumber);
        if (context == null) {
            log.warn("Reroute skipped, shipment {} was not found", event.trackingNumber());
            return;
        }

        try {
            operatorContext.runAs(context.operatorId(), null, null, () -> shipmentPort.reroute(mapper.map(event)));
        } catch (final ShipmentModificationException | ShipmentRequestRejectedException exception) {
            log.warn("Reroute skipped, shipment {} cannot be rerouted: {}", event.trackingNumber(), exception.getMessage());
            return;
        }
        log.info("Shipment {} rerouted by {}", event.trackingNumber(), event.sender().email());
    }
}
