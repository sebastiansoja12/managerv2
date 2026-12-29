package com.warehouse.delivery.api.dto;

import com.warehouse.commonassets.enumeration.delivery.DeliveryMethod;
import com.warehouse.commonassets.enumeration.delivery.PickupMethod;
import com.warehouse.commonassets.identificator.DepartmentId;
import com.warehouse.commonassets.identificator.PickupPointId;

public record DeliveryRouteDto(DepartmentId originDepartmentId,
                               PickupMethod pickupMethod,
                               PickupPointId originPickupPointId,
                               DepartmentId destinationDepartmentId,
                               DeliveryMethod deliveryMethod,
                               PickupPointId destinationPickupPointId) {
}
