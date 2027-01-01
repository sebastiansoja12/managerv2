package com.warehouse.logistics.application.port.secondary;

import com.warehouse.logistics.application.port.primary.command.DeliveryRejectRequest;
import com.warehouse.logistics.application.port.primary.result.DeliveryRejectResponse;

public interface DeliveryRejectServicePort {

    DeliveryRejectResponse reject(final DeliveryRejectRequest request);
}
