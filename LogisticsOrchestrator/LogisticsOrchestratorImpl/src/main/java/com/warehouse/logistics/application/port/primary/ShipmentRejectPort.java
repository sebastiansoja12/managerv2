package com.warehouse.logistics.application.port.primary;

import com.warehouse.logistics.application.port.primary.command.DeliveryRejectRequest;
import com.warehouse.logistics.application.port.primary.result.DeliveryRejectResponse;

public interface ShipmentRejectPort {

    DeliveryRejectResponse reject(final DeliveryRejectRequest request);
}
