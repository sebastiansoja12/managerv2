package com.warehouse.delivery.infrastructure.adapter.primary.kafka;

import com.warehouse.delivery.api.event.DeliveryChangedIntegrationEvent;
import com.warehouse.delivery.application.port.primary.DeliveryReadModelPort;
import com.warehouse.delivery.infrastructure.adapter.primary.mapper.DeliveryReadModelEventMapper;
import com.warehouse.eventoutbox.integration.annotation.IntegrationEventListener;

public class DeliveryReadModelEventListener {

    private final DeliveryReadModelPort deliveryReadModelPort;
    private final DeliveryReadModelEventMapper mapper;

    public DeliveryReadModelEventListener(final DeliveryReadModelPort deliveryReadModelPort,
                                          final DeliveryReadModelEventMapper mapper) {
        this.deliveryReadModelPort = deliveryReadModelPort;
        this.mapper = mapper;
    }

    @IntegrationEventListener(group = "delivery-read-model")
    public void handle(final DeliveryChangedIntegrationEvent event) {
        this.deliveryReadModelPort.sync(this.mapper.map(event));
    }
}
