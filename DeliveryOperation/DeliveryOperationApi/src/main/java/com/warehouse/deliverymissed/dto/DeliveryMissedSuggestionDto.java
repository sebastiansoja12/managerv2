package com.warehouse.deliverymissed.dto;

import java.time.Instant;

import com.warehouse.commonassets.enumeration.SuggestedDeliveryAction;
import com.warehouse.delivery.dto.ShipmentIdDto;

public record DeliveryMissedSuggestionDto(ShipmentIdDto shipmentId, SuggestedDeliveryAction suggestedAction,
                                          Integer deliveryAttemptNumber, Instant proposedDeliveryDate) {
}
