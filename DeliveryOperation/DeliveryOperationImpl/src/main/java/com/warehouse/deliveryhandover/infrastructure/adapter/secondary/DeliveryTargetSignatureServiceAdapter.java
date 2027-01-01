package com.warehouse.deliveryhandover.infrastructure.adapter.secondary;

import com.warehouse.commonassets.enumeration.delivery.DeliveryTargetType;
import com.warehouse.commonassets.identificator.ShipmentId;
import com.warehouse.commonassets.identificator.SignatureId;
import com.warehouse.delivery.api.DeliveryApiService;
import com.warehouse.delivery.api.dto.DeliveryTargetDto;
import com.warehouse.delivery.api.dto.RecipientSignatureDto;
import com.warehouse.deliveryhandover.application.port.secondary.RecipientSignatureServicePort;
import com.warehouse.deliveryhandover.domain.vo.RecipientConfirmation;

public class DeliveryTargetSignatureServiceAdapter implements RecipientSignatureServicePort {

    private final DeliveryApiService deliveryApiService;

    public DeliveryTargetSignatureServiceAdapter(final DeliveryApiService deliveryApiService) {
        this.deliveryApiService = deliveryApiService;
    }

    @Override
    public void registerRecipientSignature(final ShipmentId shipmentId, final SignatureId signatureId,
                                           final RecipientConfirmation recipientConfirmation) {
        this.deliveryApiService.registerRecipientSignature(new RecipientSignatureDto(
                new DeliveryTargetDto(DeliveryTargetType.SHIPMENT, shipmentId.getValue().toString()), signatureId,
                recipientConfirmation.recipientName(), recipientConfirmation.signature()));
    }
}
