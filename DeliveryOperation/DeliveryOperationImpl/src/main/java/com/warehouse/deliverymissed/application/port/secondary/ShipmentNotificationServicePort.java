package com.warehouse.deliverymissed.application.port.secondary;

import com.warehouse.commonassets.identificator.ProcessId;
import com.warehouse.commonassets.identificator.ShipmentId;

public interface ShipmentNotificationServicePort {

    void notifyDeliveryAttemptFailed(final ProcessId processId, final ShipmentId shipmentId);
}
