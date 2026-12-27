package com.warehouse.logistics.application.port.primary;

import com.warehouse.logistics.application.port.primary.command.ShipmentAcceptRequest;
import com.warehouse.logistics.application.port.primary.result.ShipmentAcceptResponse;

public interface ShipmentAcceptPort {

    ShipmentAcceptResponse accept(final ShipmentAcceptRequest request);
}
