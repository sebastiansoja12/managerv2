package com.warehouse.deliveryhandover.infrastructure.adapter.secondary;

import com.warehouse.commonassets.identificator.ProcessId;
import com.warehouse.commonassets.identificator.ShipmentId;
import com.warehouse.deliveryhandover.application.port.secondary.HandoverTokenServicePort;
import com.warehouse.deliveryhandover.domain.enumeration.HandoverTokenCheck;
import com.warehouse.deliveryhandover.domain.vo.HandoverCode;

public class HandoverTokenServiceMockAdapter implements HandoverTokenServicePort {

    @Override
    public HandoverTokenCheck redeem(final ProcessId processId,
                                     final ShipmentId shipmentId,
                                     final HandoverCode code,
                                     final boolean registeredOffline) {
        return HandoverTokenCheck.NOT_ISSUED;
    }
}
