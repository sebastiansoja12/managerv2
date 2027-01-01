package com.warehouse.deliveryhandover.infrastructure.adapter.secondary;

import com.warehouse.commonassets.identificator.ShipmentId;
import com.warehouse.commonassets.identificator.SignatureId;
import com.warehouse.deliveryhandover.application.port.secondary.RecipientSignatureServicePort;
import com.warehouse.deliveryhandover.domain.vo.RecipientConfirmation;
import com.warehouse.logisticsdelivery.api.DeliveryApiService;
import com.warehouse.logisticsdelivery.api.dto.RecipientSignatureRequestDto;

public class RecipientSignatureServiceAdapter implements RecipientSignatureServicePort {

    private final DeliveryApiService deliveryApiService;

    public RecipientSignatureServiceAdapter(final DeliveryApiService deliveryApiService) {
        this.deliveryApiService = deliveryApiService;
    }

    @Override
    public void registerRecipientSignature(final ShipmentId shipmentId, final SignatureId signatureId,
                                           final RecipientConfirmation recipientConfirmation) {
        this.deliveryApiService.registerRecipientSignature(new RecipientSignatureRequestDto(shipmentId, signatureId,
                recipientConfirmation.recipientName(), recipientConfirmation.signature()));
    }
}
