package com.warehouse.deliveryreject.application.port.secondary;

import com.warehouse.deliveryreject.domain.model.DeliveryReject;

public interface RejectRepository {
    void create(final DeliveryReject deliveryReject);
}
