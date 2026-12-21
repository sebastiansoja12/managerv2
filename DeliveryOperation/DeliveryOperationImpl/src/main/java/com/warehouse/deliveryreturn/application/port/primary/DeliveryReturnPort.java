package com.warehouse.deliveryreturn.application.port.primary;

import com.warehouse.deliveryreturn.domain.vo.DeliveryReturnRequest;
import com.warehouse.deliveryreturn.domain.vo.DeliveryReturnResponse;

public interface DeliveryReturnPort {
    DeliveryReturnResponse deliverReturn(final DeliveryReturnRequest request);
}
