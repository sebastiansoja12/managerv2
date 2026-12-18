package com.warehouse.deliverycollect.application.port.primary;

import com.warehouse.deliverycollect.application.port.primary.command.DeliveryCollectRequest;
import com.warehouse.deliverycollect.application.port.primary.result.DeliveryCollectResponse;

public interface DeliveryCollectPort {
    DeliveryCollectResponse collect(final DeliveryCollectRequest deliveryCollectRequest);
}
