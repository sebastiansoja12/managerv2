package com.warehouse.deliverymissed.domain.vo;

import java.time.Instant;

import com.warehouse.commonassets.enumeration.SuggestedDeliveryAction;
import com.warehouse.commonassets.identificator.ShipmentId;

public record DeliveryMissedResponseDetails(ShipmentId shipmentId, SuggestedDeliveryAction suggestedAction,
                                            DeliveryAttemptNumber deliveryAttemptNumber,
                                            Instant proposedDeliveryDate) {
}
