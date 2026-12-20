package com.warehouse.deliverymissed;

import com.warehouse.commonassets.identificator.ProcessId;
import com.warehouse.commonassets.identificator.ShipmentId;
import com.warehouse.deliverymissed.dto.DeliveryMissedRequestDto;
import com.warehouse.deliverymissed.dto.DeliveryMissedResponseDto;

public interface DeliveryMissedService {
    DeliveryMissedResponseDto processDeliveryMiss(final DeliveryMissedRequestDto deliveryMissedRequestDto);
    boolean isAttemptLimitReached(final ProcessId processId, final ShipmentId shipmentId);
}
