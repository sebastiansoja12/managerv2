package com.warehouse.logistics.application.port.secondary;

import com.warehouse.logistics.application.port.primary.command.ShipmentReturnCommand;
import com.warehouse.logistics.application.port.primary.result.ShipmentReturnResult;

public interface DeliveryReturnServicePort {

    ShipmentReturnResult returnShipments(ShipmentReturnCommand command);
}
