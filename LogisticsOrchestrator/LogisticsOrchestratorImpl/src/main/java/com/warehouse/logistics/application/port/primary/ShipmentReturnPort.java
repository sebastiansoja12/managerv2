package com.warehouse.logistics.application.port.primary;

import com.warehouse.logistics.application.port.primary.command.ShipmentReturnCommand;
import com.warehouse.logistics.application.port.primary.result.ShipmentReturnResult;

public interface ShipmentReturnPort {

    ShipmentReturnResult returnShipments(ShipmentReturnCommand command);
}
