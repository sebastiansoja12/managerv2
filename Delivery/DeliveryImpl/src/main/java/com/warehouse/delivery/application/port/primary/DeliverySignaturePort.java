package com.warehouse.delivery.application.port.primary;

import java.util.Optional;

import com.warehouse.commonassets.identificator.DeliveryId;
import com.warehouse.delivery.domain.model.Signature;

public interface DeliverySignaturePort {

    Optional<Signature> findSignature(final DeliveryId deliveryId);
}
