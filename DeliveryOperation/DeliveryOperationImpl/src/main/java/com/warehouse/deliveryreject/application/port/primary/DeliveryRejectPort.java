package com.warehouse.deliveryreject.application.port.primary;

import com.warehouse.deliveryreject.application.port.primary.command.DeliveryRejectRequest;
import com.warehouse.deliveryreject.application.port.primary.result.DeliveryRejectResponse;

public interface DeliveryRejectPort {
    DeliveryRejectResponse deliverReject(final DeliveryRejectRequest request);
}
