package com.warehouse.delivery.application.port.primary;

import java.util.List;

import com.warehouse.commonassets.identificator.SupplierId;
import com.warehouse.delivery.application.port.primary.command.AssignAwaitingCourierCommand;
import com.warehouse.delivery.domain.vo.AwaitingCourierDelivery;
import com.warehouse.delivery.domain.vo.AwaitingCourierQuery;

public interface CourierAssignmentPort {

    List<AwaitingCourierDelivery> findAwaitingCourier(final AwaitingCourierQuery query);

    void assignAwaitingCourier(final AssignAwaitingCourierCommand command);

    long countActiveDeliveries(final SupplierId supplierId);
}
