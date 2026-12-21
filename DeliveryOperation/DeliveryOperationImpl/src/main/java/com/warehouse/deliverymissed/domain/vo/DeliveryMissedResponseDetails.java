package com.warehouse.deliverymissed.domain.vo;

import java.time.Instant;

import com.warehouse.commonassets.enumeration.SuggestedDeliveryAction;
import com.warehouse.commonassets.identificator.ShipmentId;
import com.warehouse.commonassets.identificator.TrackingNumber;

public record DeliveryMissedResponseDetails(ShipmentId shipmentId, TrackingNumber trackingNumber,
                                            SuggestedDeliveryAction suggestedAction,
                                            DeliveryAttemptNumber deliveryAttemptNumber, int maxDeliveryAttempts,
                                            Instant proposedDeliveryDate) {
}
