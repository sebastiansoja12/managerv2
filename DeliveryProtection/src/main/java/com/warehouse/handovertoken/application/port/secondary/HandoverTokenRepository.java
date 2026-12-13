package com.warehouse.handovertoken.application.port.secondary;

import java.util.Optional;

import com.warehouse.deliveryprotection.identificator.HandoverTokenRequestId;
import com.warehouse.deliveryprotection.identificator.OperatorId;
import com.warehouse.deliveryprotection.identificator.ShipmentId;
import com.warehouse.handovertoken.domain.model.HandoverToken;

public interface HandoverTokenRepository {
    boolean existsByRequestId(final HandoverTokenRequestId requestId);

    Optional<HandoverToken> findLatestByShipmentId(final ShipmentId shipmentId, final OperatorId operatorId);

    void createOrUpdate(final HandoverToken handoverToken);
}
