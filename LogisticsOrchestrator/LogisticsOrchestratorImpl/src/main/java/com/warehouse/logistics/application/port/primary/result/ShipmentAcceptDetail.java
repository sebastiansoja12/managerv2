package com.warehouse.logistics.application.port.primary.result;

import com.warehouse.commonassets.identificator.ShipmentId;
import com.warehouse.commonassets.identificator.TrackingNumber;
import com.warehouse.logistics.domain.enumeration.AcceptFailureReason;

public record ShipmentAcceptDetail(TrackingNumber trackingNumber,
                                   ShipmentId shipmentId,
                                   boolean accepted,
                                   String errorCode,
                                   String errorMessage) {

    public static ShipmentAcceptDetail accepted(final TrackingNumber trackingNumber, final ShipmentId shipmentId) {
        return new ShipmentAcceptDetail(trackingNumber, shipmentId, true, null, null);
    }

    public static ShipmentAcceptDetail failed(final TrackingNumber trackingNumber, final String errorMessage) {
        return new ShipmentAcceptDetail(trackingNumber, null, false, null, errorMessage);
    }

    public static ShipmentAcceptDetail rejected(final TrackingNumber trackingNumber,
                                                final AcceptFailureReason reason) {
        return new ShipmentAcceptDetail(trackingNumber, null, false, reason.name(), reason.message());
    }
}
