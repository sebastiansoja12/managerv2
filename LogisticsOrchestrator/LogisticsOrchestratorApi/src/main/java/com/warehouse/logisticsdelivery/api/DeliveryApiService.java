package com.warehouse.logisticsdelivery.api;

import com.warehouse.commonassets.identificator.ShipmentId;
import com.warehouse.logisticsdelivery.api.dto.CollectShipmentDeliveryRequestDto;
import com.warehouse.logisticsdelivery.api.dto.DeliveryAttemptRequestDto;
import com.warehouse.logisticsdelivery.api.dto.DeliveryAttemptResultDto;
import com.warehouse.logisticsdelivery.api.dto.RecipientSignatureRequestDto;
import com.warehouse.logisticsdelivery.api.dto.ShipmentDeliveryDto;

import java.util.Optional;

public interface DeliveryApiService {

    DeliveryAttemptResultDto recordAttempt(final DeliveryAttemptRequestDto attemptRequest);

    ShipmentDeliveryDto getShipmentDelivery(final ShipmentId shipmentId);

    Optional<ShipmentDeliveryDto> findActiveShipmentDelivery(final ShipmentId shipmentId);

    void registerRecipientSignature(final RecipientSignatureRequestDto recipientSignatureRequest);

    void collectShipmentDelivery(final CollectShipmentDeliveryRequestDto collectRequest);
}
