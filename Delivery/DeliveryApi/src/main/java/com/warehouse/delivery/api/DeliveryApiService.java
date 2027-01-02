package com.warehouse.delivery.api;

import java.util.Optional;

import com.warehouse.delivery.api.dto.DeliveryDto;
import com.warehouse.delivery.api.dto.DeliveryTargetDto;
import com.warehouse.delivery.api.dto.RecipientSignatureDto;

public interface DeliveryApiService {

    Optional<DeliveryDto> findActiveDelivery(final DeliveryTargetDto target);

    Optional<DeliveryDto> findLatestDelivery(final DeliveryTargetDto target);

    DeliveryDto getLatestDelivery(final DeliveryTargetDto target);

    void registerRecipientSignature(final RecipientSignatureDto recipientSignature);
}
