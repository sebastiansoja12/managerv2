package com.warehouse.deliveryhandover.application.port.primary;

import com.warehouse.deliveryhandover.application.port.primary.command.DeliveryHandoverRequest;
import com.warehouse.deliveryhandover.application.port.primary.result.DeliveryHandoverResponse;

public interface DeliveryHandoverPort {
    DeliveryHandoverResponse handOver(final DeliveryHandoverRequest request);
}
