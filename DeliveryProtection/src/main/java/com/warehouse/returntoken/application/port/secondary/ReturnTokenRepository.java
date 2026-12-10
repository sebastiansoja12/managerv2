package com.warehouse.returntoken.application.port.secondary;

import java.util.Optional;

import com.warehouse.deliveryprotection.identificator.DepartmentId;
import com.warehouse.deliveryprotection.identificator.OperatorId;
import com.warehouse.deliveryprotection.identificator.ShipmentId;
import com.warehouse.returntoken.domain.model.ReturnToken;

public interface ReturnTokenRepository {
    Optional<ReturnToken> findActiveByShipmentId(final ShipmentId shipmentId, final OperatorId operatorId);

    Optional<ReturnToken> findLatestByShipmentId(final ShipmentId shipmentId, final OperatorId operatorId);

    boolean existsActiveByDigest(final DepartmentId departmentId, final String tokenDigest,
                                 final OperatorId operatorId);

    Optional<ReturnToken> findActiveByDigest(final DepartmentId departmentId, final String tokenDigest,
                                             final OperatorId operatorId);

    Optional<ReturnToken> findLatestRedeemedByDigest(final DepartmentId departmentId, final String tokenDigest,
                                                     final OperatorId operatorId);

    void createOrUpdate(final ReturnToken returnToken);
}
