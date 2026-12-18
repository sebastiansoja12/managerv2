package com.warehouse.logistics.application.port.secondary;

import com.warehouse.logistics.application.port.primary.command.DeliveryCollectRequest;
import com.warehouse.logistics.application.port.primary.result.DeliveryCollectResponse;

public interface DeliveryCollectServicePort {

    DeliveryCollectResponse collect(final DeliveryCollectRequest deliveryCollectRequest);
}
