package com.warehouse.deliverymissed.infrastructure.adapter.primary.mapper;

import org.mapstruct.Mapper;

import com.warehouse.delivery.dto.ShipmentIdDto;
import com.warehouse.deliverymissed.application.port.primary.result.DeliveryMissedResponse;
import com.warehouse.deliverymissed.domain.vo.DeliveryMissedResponseDetails;
import com.warehouse.deliverymissed.dto.DeliveryMissedResponseDto;
import com.warehouse.deliverymissed.dto.DeliveryMissedSuggestionDto;

@Mapper
public interface DeliveryMissedResponseMapper {

    default DeliveryMissedResponseDto map(final DeliveryMissedResponse response) {
        return new DeliveryMissedResponseDto(response.deliveryMissedResponseDetails()
                .stream()
                .map(this::map)
                .toList());
    }

    default DeliveryMissedSuggestionDto map(final DeliveryMissedResponseDetails details) {
        return new DeliveryMissedSuggestionDto(ShipmentIdDto.from(details.shipmentId()), details.trackingNumber(),
                details.suggestedAction(), details.deliveryAttemptNumber().value(), details.maxDeliveryAttempts(),
                details.proposedDeliveryDate());
    }
}
