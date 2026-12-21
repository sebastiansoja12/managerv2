package com.warehouse.deliverymissed.dto;

import java.time.Instant;

import com.warehouse.commonassets.enumeration.SuggestedDeliveryAction;
import com.warehouse.commonassets.identificator.TrackingNumber;
import com.warehouse.delivery.dto.ShipmentIdDto;

public record DeliveryMissedSuggestionDto(ShipmentIdDto shipmentId, TrackingNumber trackingNumber,
                                          SuggestedDeliveryAction suggestedAction,
                                          Integer deliveryAttemptNumber, Integer maxDeliveryAttempts,
                                          Instant proposedDeliveryDate) {
}
