package com.warehouse.logistics.application.port.secondary;

import com.warehouse.commonassets.identificator.ProcessId;
import com.warehouse.commonassets.identificator.ShipmentId;
import com.warehouse.logistics.application.port.primary.command.ShipmentMissedCommand;
import com.warehouse.logistics.application.port.primary.result.ShipmentMissedResult;

public interface DeliveryMissedServicePort {

    ShipmentMissedResult reportMissed(final ShipmentMissedCommand command);

    boolean isAttemptLimitReached(final ProcessId processId, final ShipmentId shipmentId);
}
