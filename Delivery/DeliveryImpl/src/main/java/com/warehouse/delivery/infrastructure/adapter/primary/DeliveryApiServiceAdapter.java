package com.warehouse.delivery.infrastructure.adapter.primary;

import com.warehouse.delivery.application.port.primary.DeliveryPort;
import com.warehouse.delivery.infrastructure.adapter.DeliveryApiService;

public class DeliveryApiServiceAdapter implements DeliveryApiService {

    private final DeliveryPort deliveryPort;

    public DeliveryApiServiceAdapter(final DeliveryPort deliveryPort) {
        this.deliveryPort = deliveryPort;
    }
}
