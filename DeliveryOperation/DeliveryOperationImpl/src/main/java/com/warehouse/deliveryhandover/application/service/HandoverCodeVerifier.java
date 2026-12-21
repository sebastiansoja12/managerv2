package com.warehouse.deliveryhandover.application.service;

import com.warehouse.commonassets.identificator.ShipmentId;
import com.warehouse.deliveryhandover.application.port.secondary.HandoverTokenServicePort;
import com.warehouse.deliveryhandover.application.port.secondary.ShipmentHandoverServicePort;
import com.warehouse.deliveryhandover.domain.enumeration.HandoverFailureReason;
import com.warehouse.deliveryhandover.domain.enumeration.HandoverTokenCheck;
import com.warehouse.deliveryhandover.domain.model.DeliveryHandover;
import com.warehouse.deliveryhandover.domain.vo.HandoverShipment;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Optional;

public class HandoverCodeVerifier {

    private static final Logger log = LoggerFactory.getLogger(HandoverCodeVerifier.class);

    private final ShipmentHandoverServicePort shipmentHandoverServicePort;

    private final HandoverTokenServicePort handoverTokenServicePort;

    public HandoverCodeVerifier(final ShipmentHandoverServicePort shipmentHandoverServicePort,
                                final HandoverTokenServicePort handoverTokenServicePort) {
        this.shipmentHandoverServicePort = shipmentHandoverServicePort;
        this.handoverTokenServicePort = handoverTokenServicePort;
    }

    public Optional<HandoverFailureReason> verify(final DeliveryHandover handover, final HandoverShipment shipment) {
        final Optional<ShipmentId> shipmentId;
        try {
            shipmentId = shipmentHandoverServicePort.findShipmentId(shipment.trackingNumber());
        } catch (final RuntimeException exception) {
            log.warn("Shipment lookup failed for tracking number {} in handover process {}",
                    shipment.trackingNumber().value(), handover.processId().value(), exception);
            return Optional.of(HandoverFailureReason.CODE_NOT_CHECKED);
        }
        if (shipmentId.isEmpty()) {
            return Optional.of(HandoverFailureReason.SHIPMENT_NOT_FOUND);
        }

        final HandoverTokenCheck check = redeem(handover, shipment, shipmentId.get());
        final Optional<HandoverFailureReason> refusalReason = handover.refusalReason(check);
        if (refusalReason.isEmpty() && !check.passed()) {
            log.info("Signature accepted instead of code for tracking number {} in process {}: code check {}, "
                            + "registeredOffline={}", shipment.trackingNumber().value(), handover.processId().value(),
                    check, handover.registeredOffline());
        }
        return refusalReason;
    }

    private HandoverTokenCheck redeem(final DeliveryHandover handover,
                                      final HandoverShipment shipment,
                                      final ShipmentId shipmentId) {
        try {
            return handoverTokenServicePort.redeem(handover.processId(), shipmentId, shipment.code(),
                    handover.registeredOffline());
        } catch (final RuntimeException exception) {
            log.warn("Handover code check failed for tracking number {} in handover process {}",
                    shipment.trackingNumber().value(), handover.processId().value(), exception);
            return HandoverTokenCheck.REFUSED;
        }
    }
}
