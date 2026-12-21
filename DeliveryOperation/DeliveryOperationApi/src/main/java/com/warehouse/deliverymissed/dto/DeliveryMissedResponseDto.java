package com.warehouse.deliverymissed.dto;

import java.util.List;

public record DeliveryMissedResponseDto(List<DeliveryMissedSuggestionDto> suggestions) {
}
