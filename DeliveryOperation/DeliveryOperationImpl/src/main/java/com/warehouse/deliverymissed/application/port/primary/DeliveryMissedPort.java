package com.warehouse.deliverymissed.application.port.primary;

import com.warehouse.deliverymissed.application.port.primary.command.DeliveryMissedRequest;
import com.warehouse.deliverymissed.application.port.primary.result.DeliveryMissedResponse;

public interface DeliveryMissedPort {
    DeliveryMissedResponse process(final DeliveryMissedRequest request);
}
