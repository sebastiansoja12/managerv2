package com.warehouse.deliveryhandover.domain.validator;

import com.warehouse.deliveryhandover.domain.enumeration.HandoverFailureReason;
import com.warehouse.deliveryhandover.domain.enumeration.HandoverType;
import com.warehouse.deliveryhandover.domain.model.DeliveryHandover;
import com.warehouse.deliveryhandover.domain.vo.HandoverRequirements;
import com.warehouse.deliveryhandover.domain.vo.HandoverShipment;

import java.util.Optional;

public class DeliveryScanValidator {

    public Optional<HandoverFailureReason> validate(final HandoverShipment shipment,
                                                    final DeliveryHandover handover,
                                                    final HandoverRequirements requirements) {
        final boolean scanRequired = requirements.deliveryScan() && !handover.signedOffline();
        HandoverFailureReason failureReason = null;
        if (scanRequired && isManual(shipment)) {
            failureReason = HandoverFailureReason.SCAN_REQUIRED;
        } else if (scanRequired && !requirements.skipInvalidShipments()
                && handover.shipments().stream().anyMatch(this::isManual)) {
            failureReason = HandoverFailureReason.REQUEST_REJECTED;
        }
        return Optional.ofNullable(failureReason);
    }

    private boolean isManual(final HandoverShipment shipment) {
        return shipment.handoverType() == HandoverType.MANUAL;
    }
}
