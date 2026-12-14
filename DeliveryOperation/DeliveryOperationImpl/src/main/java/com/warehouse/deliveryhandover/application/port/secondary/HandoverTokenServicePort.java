package com.warehouse.deliveryhandover.application.port.secondary;

import com.warehouse.commonassets.identificator.ProcessId;
import com.warehouse.commonassets.identificator.ShipmentId;
import com.warehouse.deliveryhandover.domain.enumeration.HandoverTokenCheck;
import com.warehouse.deliveryhandover.domain.vo.HandoverCode;

public interface HandoverTokenServicePort {
    HandoverTokenCheck redeem(final ProcessId processId,
                              final ShipmentId shipmentId,
                              final HandoverCode code,
                              final boolean registeredOffline);
}
