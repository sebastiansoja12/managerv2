package com.warehouse.handovertoken.application.port.secondary;

import java.time.Instant;
import java.util.Optional;

import com.warehouse.deliveryprotection.identificator.HandoverTokenRequestId;
import com.warehouse.deliveryprotection.identificator.OperatorId;
import com.warehouse.deliveryprotection.identificator.ShipmentId;
import com.warehouse.handovertoken.domain.model.HandoverToken;

public interface HandoverTokenRepository {
    boolean existsByRequestId(final HandoverTokenRequestId requestId);

    boolean existsRequestedAfter(final ShipmentId shipmentId, final OperatorId operatorId,
                                 final Instant requestedAt);

    Optional<HandoverToken> findLatestByShipmentId(final ShipmentId shipmentId, final OperatorId operatorId);

    void createOrUpdate(final HandoverToken handoverToken);
}
