package com.warehouse.shipment.application.port.secondary;

import com.warehouse.commonassets.identificator.TenantId;

public interface OperatorServicePort {
    boolean isActive(final TenantId operatorId);
}
