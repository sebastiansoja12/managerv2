package com.warehouse.deliveryhandover.application.port.secondary;

import com.warehouse.commonassets.identificator.ProcessId;
import com.warehouse.deliveryhandover.domain.enumeration.HandoverFailureReason;
import com.warehouse.deliveryhandover.domain.vo.HandoverShipment;

public interface ProcessHubServicePort {
    void registerHandoverRejection(final ProcessId processId, final HandoverShipment shipment,
                                   final HandoverFailureReason failureReason);
}
