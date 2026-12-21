package com.warehouse.deliveryhandover.domain.vo;

import com.warehouse.commonassets.identificator.ShipmentId;
import com.warehouse.commonassets.identificator.TrackingNumber;
import com.warehouse.deliveryhandover.domain.enumeration.HandoverFailureReason;

public record HandoverResponse(TrackingNumber trackingNumber,
                               ShipmentId shipmentId,
                               boolean handedOver,
                               String errorCode,
                               String errorMessage) {

    public static HandoverResponse handedOver(final TrackingNumber trackingNumber, final ShipmentId shipmentId) {
        return new HandoverResponse(trackingNumber, shipmentId, true, null, null);
    }

    public static HandoverResponse failed(final TrackingNumber trackingNumber, final HandoverFailureReason reason) {
        return new HandoverResponse(trackingNumber, null, false, reason.name(), reason.message());
    }

    public static HandoverResponse failed(final TrackingNumber trackingNumber, final String errorMessage) {
        return new HandoverResponse(trackingNumber, null, false, null, errorMessage);
    }
}
