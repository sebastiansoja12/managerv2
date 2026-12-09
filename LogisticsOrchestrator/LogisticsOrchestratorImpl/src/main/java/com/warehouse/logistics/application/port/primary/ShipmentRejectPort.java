package com.warehouse.logistics.application.port.primary;

import com.warehouse.logistics.application.port.primary.command.ShipmentRejectCommand;
import com.warehouse.logistics.application.port.primary.result.ShipmentRejectResult;

public interface ShipmentRejectPort {

    ShipmentRejectResult reject(ShipmentRejectCommand command);
}
