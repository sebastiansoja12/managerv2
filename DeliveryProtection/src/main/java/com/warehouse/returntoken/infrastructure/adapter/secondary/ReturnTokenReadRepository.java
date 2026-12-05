package com.warehouse.returntoken.infrastructure.adapter.secondary;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.warehouse.commonassets.identificator.OperatorId;
import com.warehouse.commonassets.identificator.ShipmentId;
import com.warehouse.returntoken.domain.enumeration.ReturnTokenStatus;
import com.warehouse.returntoken.infrastructure.adapter.secondary.entity.ReturnTokenEntity;
import com.warehouse.commonassets.identificator.ReturnTokenId;

public interface ReturnTokenReadRepository extends JpaRepository<ReturnTokenEntity, ReturnTokenId> {
    Optional<ReturnTokenEntity> findByShipmentIdAndStatusAndOperatorId(final ShipmentId shipmentId,
                                                                       final ReturnTokenStatus status,
                                                                       final OperatorId operatorId);

    Optional<ReturnTokenEntity> findFirstByShipmentIdAndOperatorIdOrderByCreatedAtDesc(final ShipmentId shipmentId,
                                                                                       final OperatorId operatorId);
}
