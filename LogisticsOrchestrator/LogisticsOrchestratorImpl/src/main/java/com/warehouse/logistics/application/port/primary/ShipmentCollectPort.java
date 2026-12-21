package com.warehouse.logistics.application.port.primary;

import com.warehouse.logistics.application.port.primary.command.DeliveryCollectRequest;
import com.warehouse.logistics.application.port.primary.result.DeliveryCollectResponse;



public interface ShipmentCollectPort {
    DeliveryCollectResponse collect(final DeliveryCollectRequest deliveryCollectRequest);
}
