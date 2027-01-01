package com.warehouse.delivery.api;

import java.util.List;

import com.warehouse.commonassets.enumeration.delivery.DeliveryAttemptResult;
import com.warehouse.commonassets.identificator.DeliveryId;
import com.warehouse.commonassets.identificator.DeliveryStepId;
import com.warehouse.commonassets.identificator.DepartmentId;
import com.warehouse.commonassets.identificator.SupplierId;
import com.warehouse.commonassets.identificator.VehicleId;
import com.warehouse.delivery.api.dto.DeliveryDto;
import com.warehouse.delivery.api.dto.DeliveryPlanDto;

public interface McpDeliveryApiService {

    DeliveryDto getDelivery(final DeliveryId deliveryId);

    List<DeliveryDto> findDeliveries(final DepartmentId departmentId, final SupplierId supplierId,
                                     final int offset, final int limit);

    void assignCourier(final DeliveryId deliveryId, final SupplierId supplierId, final VehicleId vehicleId);

    void unassignCourier(final DeliveryId deliveryId);

    void changePlan(final DeliveryId deliveryId, final DeliveryPlanDto plan);

    void changeStepComment(final DeliveryId deliveryId, final DeliveryStepId stepId, final String comment);

    void correctAttemptResult(final DeliveryId deliveryId, final DeliveryStepId stepId,
                              final DeliveryAttemptResult result);

    void cancelDelivery(final DeliveryId deliveryId);
}
