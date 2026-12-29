package com.warehouse.delivery.application.port.secondary;

import com.warehouse.delivery.api.event.snapshot.DeliveryEventData;
import com.warehouse.delivery.domain.vo.DeliverySnapshot;

public interface DeliveryEventDataMapperPort {

    DeliveryEventData map(final DeliverySnapshot delivery);
}
