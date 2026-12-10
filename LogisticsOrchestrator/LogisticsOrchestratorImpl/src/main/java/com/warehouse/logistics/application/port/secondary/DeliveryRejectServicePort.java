package com.warehouse.logistics.application.port.secondary;

import com.warehouse.logistics.application.port.primary.command.ShipmentRejectCommand;
import com.warehouse.logistics.application.port.primary.result.ShipmentRejectResult;

public interface DeliveryRejectServicePort {

    ShipmentRejectResult reject(ShipmentRejectCommand command);
}
