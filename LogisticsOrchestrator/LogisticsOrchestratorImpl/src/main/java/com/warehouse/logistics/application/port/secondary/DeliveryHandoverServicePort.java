package com.warehouse.logistics.application.port.secondary;

import com.warehouse.logistics.application.port.primary.command.ShipmentHandoverRequest;
import com.warehouse.logistics.application.port.primary.result.ShipmentHandoverResponse;

public interface DeliveryHandoverServicePort {
    ShipmentHandoverResponse handOver(final ShipmentHandoverRequest request);
}
