package com.warehouse.returning.application.service;

import java.time.Clock;
import java.time.Instant;

import com.warehouse.commonassets.identificator.TrackingNumber;
import com.warehouse.eventoutbox.application.port.secondary.DomainEventPublisher;
import com.warehouse.returning.application.port.primary.result.ClientReturnCreated;
import com.warehouse.returning.application.port.secondary.ShipmentServicePort;
import com.warehouse.returning.domain.enumeration.ReasonCode;
import com.warehouse.returning.domain.event.ClientReturnRegistered;
import com.warehouse.returning.domain.exception.ReturnRequestAlreadyRegisteredException;
import com.warehouse.returning.domain.vo.ClientReturnRequester;
import com.warehouse.returning.domain.vo.CreatedReturn;
import com.warehouse.returning.domain.vo.ReturnRequestCodeValue;
import com.warehouse.returning.domain.vo.ReturnRequestShipment;

public class ClientReturnRegistrar {

    private final ReturnRequestCodeRedeemer returnRequestCodeRedeemer;
    private final ReturnCreationService returnCreationService;
    private final ShipmentServicePort shipmentServicePort;
    private final DomainEventPublisher domainEventPublisher;
    private final Clock clock;

    public ClientReturnRegistrar(final ReturnRequestCodeRedeemer returnRequestCodeRedeemer,
                                 final ReturnCreationService returnCreationService,
                                 final ShipmentServicePort shipmentServicePort,
                                 final DomainEventPublisher domainEventPublisher,
                                 final Clock clock) {
        this.returnRequestCodeRedeemer = returnRequestCodeRedeemer;
        this.returnCreationService = returnCreationService;
        this.shipmentServicePort = shipmentServicePort;
        this.domainEventPublisher = domainEventPublisher;
        this.clock = clock;
    }

    public ClientReturnCreated register(final ReturnRequestShipment shipment,
                                        final ReturnRequestCodeValue code,
                                        final ReasonCode reasonCode) {
        if (!shipment.isReturnable()) {
            throw new ReturnRequestAlreadyRegisteredException();
        }
        final Instant now = clock.instant();
        returnRequestCodeRedeemer.redeem(shipment.shipmentId(), code, now);
        final CreatedReturn createdReturn = returnCreationService.create(shipment.toReturnableShipment(),
                shipment.destinationDepartmentId(), ClientReturnRequester.USER_ID, ClientReturnRequester.REASON,
                reasonCode).getFirst();
        final TrackingNumber returnTrackingNumber = shipmentServicePort
                .getShipment(createdReturn.returnShipmentId())
                .trackingNumber();
        domainEventPublisher.publish(new ClientReturnRegistered(shipment, returnTrackingNumber,
                createdReturn.returnToken(), now));
        return new ClientReturnCreated(shipment.trackingNumber(), returnTrackingNumber, createdReturn.returnToken());
    }
}
