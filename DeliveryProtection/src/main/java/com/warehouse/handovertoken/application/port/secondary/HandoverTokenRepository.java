package com.warehouse.handovertoken.application.port.secondary;

import java.time.Instant;
import java.util.Optional;

import com.warehouse.deliveryprotection.identificator.HandoverTokenRequestId;
import com.warehouse.deliveryprotection.identificator.TenantId;
import com.warehouse.deliveryprotection.identificator.ShipmentId;
import com.warehouse.handovertoken.domain.model.HandoverToken;

public interface HandoverTokenRepository {
    boolean existsByRequestId(final HandoverTokenRequestId requestId);

    boolean existsRequestedAfter(final ShipmentId shipmentId, final TenantId tenantId,
                                 final Instant requestedAt);

    Optional<HandoverToken> findLatestByShipmentId(final ShipmentId shipmentId, final TenantId tenantId);

    void createOrUpdate(final HandoverToken handoverToken);
}
