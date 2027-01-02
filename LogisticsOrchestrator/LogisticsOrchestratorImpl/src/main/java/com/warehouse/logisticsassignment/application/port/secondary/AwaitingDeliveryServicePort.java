package com.warehouse.logisticsassignment.application.port.secondary;

import com.warehouse.commonassets.identificator.SupplierId;
import com.warehouse.logisticsassignment.domain.vo.Courier;

import java.util.List;

public interface AwaitingDeliveryServicePort {

    List<AssignmentCandidate> findAwaitingCourier(final AwaitingCourierQuery query);

    boolean assignCourier(final AssignmentCandidate candidate, final Courier courier);

    long countActiveBySupplier(final SupplierId supplierId);
}
