package com.warehouse.shipment.application.service;

import java.time.Instant;

import org.springframework.transaction.annotation.Transactional;

import com.warehouse.commonassets.identificator.DepartmentId;
import com.warehouse.commonassets.identificator.ShipmentId;
import com.warehouse.eventoutbox.application.port.secondary.DomainEventPublisher;
import com.warehouse.shipment.application.port.primary.result.ShipmentRerouteResult;
import com.warehouse.shipment.application.port.secondary.ShipmentRepository;
import com.warehouse.shipment.domain.event.ShipmentDestinationChanged;
import com.warehouse.shipment.domain.event.ShipmentRecipientChanged;
import com.warehouse.shipment.domain.event.ShipmentRerouted;
import com.warehouse.shipment.domain.event.ShipmentSenderChanged;
import com.warehouse.shipment.domain.model.Shipment;
import com.warehouse.shipment.domain.vo.Party;
import com.warehouse.shipment.domain.vo.ShipmentSnapshot;

public class ShipmentAddressChangeService {

    private final ShipmentRepository shipmentRepository;
    private final DomainEventPublisher domainEventPublisher;

    public ShipmentAddressChangeService(final ShipmentRepository shipmentRepository,
                                        final DomainEventPublisher domainEventPublisher) {
        this.shipmentRepository = shipmentRepository;
        this.domainEventPublisher = domainEventPublisher;
    }

    @Transactional
    public void changeSender(final ShipmentId shipmentId, final Party sender) {
        final Shipment shipment = this.shipmentRepository.findById(shipmentId);
        final ShipmentSnapshot previousSnapshot = shipment.snapshot();
        shipment.changeSender(sender);
        this.shipmentRepository.createOrUpdate(shipment);
        this.domainEventPublisher.publish(new ShipmentSenderChanged(previousSnapshot, shipment.snapshot(),
                Instant.now()));
    }

    @Transactional
    public void changeRecipient(final Shipment shipment,
                                final Party recipient,
                                final DepartmentId destinationDepartmentId) {
        final boolean destinationChanged = !shipment.recipientAddressMatches(recipient);
        final ShipmentSnapshot previousSnapshot = shipment.snapshot();
        shipment.changeRecipient(recipient);
        this.shipmentRepository.createOrUpdate(shipment);
        this.domainEventPublisher.publish(new ShipmentRecipientChanged(previousSnapshot, shipment.snapshot(),
                Instant.now()));
        if (destinationChanged) {
            this.domainEventPublisher.publish(new ShipmentDestinationChanged(shipment.snapshot(),
                    destinationDepartmentId, Instant.now()));
        }
    }

    @Transactional
    public ShipmentRerouteResult reroute(final Shipment shipment,
                                         final Party sender,
                                         final Party recipient,
                                         final DepartmentId destinationDepartmentId) {
        final boolean destinationChanged = !shipment.recipientAddressMatches(recipient);
        final ShipmentSnapshot previousSnapshot = shipment.snapshot();
        shipment.reroute(sender, recipient);
        this.shipmentRepository.createOrUpdate(shipment);
        if (destinationChanged) {
            this.domainEventPublisher.publish(new ShipmentDestinationChanged(shipment.snapshot(),
                    destinationDepartmentId, Instant.now()));
        }
        this.domainEventPublisher.publish(new ShipmentRerouted(previousSnapshot, shipment.snapshot(), Instant.now()));
        return new ShipmentRerouteResult(shipment.snapshot(), shipment.canBeRerouted());
    }
}
