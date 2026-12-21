package com.warehouse.deliverymissed.application.port.primary;

import com.warehouse.commonassets.identificator.ProcessId;
import com.warehouse.commonassets.identificator.ShipmentId;
import com.warehouse.deliverymissed.application.port.primary.command.DeliveryMissedRequest;
import com.warehouse.deliverymissed.application.port.primary.result.DeliveryMissedResponse;

public interface DeliveryMissedPort {
    DeliveryMissedResponse process(final DeliveryMissedRequest request);
    boolean isAttemptLimitReached(final ProcessId processId, final ShipmentId shipmentId);
}
