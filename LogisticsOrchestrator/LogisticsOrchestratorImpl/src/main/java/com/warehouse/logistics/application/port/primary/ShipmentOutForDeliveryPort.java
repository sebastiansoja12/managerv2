package com.warehouse.logistics.application.port.primary;

import com.warehouse.logistics.application.port.primary.command.ShipmentOutForDeliveryCommand;
import com.warehouse.logistics.application.port.primary.result.ShipmentOutForDeliveryResult;

public interface ShipmentOutForDeliveryPort {
    ShipmentOutForDeliveryResult sendOutForDelivery(final ShipmentOutForDeliveryCommand command);
}
