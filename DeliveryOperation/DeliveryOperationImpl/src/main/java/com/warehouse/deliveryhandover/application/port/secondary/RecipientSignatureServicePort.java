package com.warehouse.deliveryhandover.application.port.secondary;

import com.warehouse.commonassets.identificator.ShipmentId;
import com.warehouse.commonassets.identificator.SignatureId;
import com.warehouse.deliveryhandover.domain.vo.RecipientConfirmation;

public interface RecipientSignatureServicePort {

    void registerRecipientSignature(final ShipmentId shipmentId, final SignatureId signatureId,
                                    final RecipientConfirmation recipientConfirmation);
}
