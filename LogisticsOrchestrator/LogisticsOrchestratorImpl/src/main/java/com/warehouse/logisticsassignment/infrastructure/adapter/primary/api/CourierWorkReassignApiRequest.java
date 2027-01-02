package com.warehouse.logisticsassignment.infrastructure.adapter.primary.api;

import java.util.List;

public record CourierWorkReassignApiRequest(List<DeliveryIdDto> deliveryIds,
                                            SupplierIdDto currentSupplierId,
                                            SupplierIdDto nextSupplierId,
                                            VehicleIdDto nextVehicleId) {
}
