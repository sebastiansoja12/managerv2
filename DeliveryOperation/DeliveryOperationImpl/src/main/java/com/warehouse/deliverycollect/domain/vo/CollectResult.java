package com.warehouse.deliverycollect.domain.vo;

import com.warehouse.commonassets.identificator.ShipmentId;
import com.warehouse.commonassets.identificator.TrackingNumber;
import com.warehouse.deliverycollect.domain.enumeration.CollectFailureReason;

public record CollectResult(TrackingNumber trackingNumber,
                            ShipmentId shipmentId,
                            boolean collected,
                            String errorCode,
                            String errorMessage) {

    public static CollectResult collected(final TrackingNumber trackingNumber, final ShipmentId shipmentId) {
        return new CollectResult(trackingNumber, shipmentId, true, null, null);
    }

    public static CollectResult failed(final TrackingNumber trackingNumber, final String errorMessage) {
        return new CollectResult(trackingNumber, null, false, null, errorMessage);
    }

    public static CollectResult rejected(final TrackingNumber trackingNumber, final CollectFailureReason failureReason) {
        return new CollectResult(trackingNumber, null, false, failureReason.name(), failureReason.message());
    }
}
