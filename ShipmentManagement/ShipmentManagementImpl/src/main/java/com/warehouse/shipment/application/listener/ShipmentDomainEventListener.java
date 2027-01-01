package com.warehouse.shipment.application.listener;

import com.warehouse.shipment.application.port.primary.ShipmentPort;
import com.warehouse.shipment.domain.event.ShipmentRedirected;
import com.warehouse.shipment.domain.event.ShipmentReturned;
import com.warehouse.shipment.domain.vo.ShipmentSnapshot;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
public class ShipmentDomainEventListener {

    private final ShipmentPort shipmentPort;

    public ShipmentDomainEventListener(final ShipmentPort shipmentPort) {
        this.shipmentPort = shipmentPort;
    }

    @EventListener
    public void handle(final ShipmentReturned event) {
        final ShipmentSnapshot snapshot = event.getSnapshot();
        this.shipmentPort.returnToSender(snapshot.shipmentId());
    }

    @EventListener
    public void handle(final ShipmentRedirected event) {
        final ShipmentSnapshot snapshot = event.getSnapshot();
        this.shipmentPort.redirectShipmentToSender(snapshot.shipmentId());
    }
}
