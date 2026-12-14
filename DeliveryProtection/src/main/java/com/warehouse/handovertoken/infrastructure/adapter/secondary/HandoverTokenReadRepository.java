package com.warehouse.handovertoken.infrastructure.adapter.secondary;

import java.time.Instant;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.warehouse.deliveryprotection.identificator.HandoverTokenId;
import com.warehouse.deliveryprotection.identificator.HandoverTokenRequestId;
import com.warehouse.deliveryprotection.identificator.OperatorId;
import com.warehouse.deliveryprotection.identificator.ShipmentId;
import com.warehouse.handovertoken.infrastructure.adapter.secondary.entity.HandoverTokenEntity;

public interface HandoverTokenReadRepository extends JpaRepository<HandoverTokenEntity, HandoverTokenId> {
    boolean existsByRequestId(final HandoverTokenRequestId requestId);

    boolean existsByShipmentIdAndOperatorIdAndRequestedAtAfter(
            final ShipmentId shipmentId, final OperatorId operatorId, final Instant requestedAt);

    Optional<HandoverTokenEntity> findFirstByShipmentIdAndOperatorIdOrderByRequestedAtDesc(
            final ShipmentId shipmentId, final OperatorId operatorId);
}
