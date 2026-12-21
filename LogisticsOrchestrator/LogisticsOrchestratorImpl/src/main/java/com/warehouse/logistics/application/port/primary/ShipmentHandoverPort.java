package com.warehouse.logistics.application.port.primary;

import com.warehouse.logistics.application.port.primary.command.ShipmentHandoverRequest;
import com.warehouse.logistics.application.port.primary.result.ShipmentHandoverResponse;

public interface ShipmentHandoverPort {
    ShipmentHandoverResponse handOver(final ShipmentHandoverRequest request);
}
