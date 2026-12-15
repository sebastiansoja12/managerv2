package com.warehouse.deliverymissed.application.port.secondary;

import com.warehouse.commonassets.identificator.ShipmentId;
import com.warehouse.deliverymissed.domain.vo.DeliveryAttemptNumber;

public interface DeliveryMissedDetailsRepository {
    DeliveryAttemptNumber countAttempts(final ShipmentId shipmentId);
}
