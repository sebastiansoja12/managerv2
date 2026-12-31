package com.warehouse.delivery.infrastructure.adapter.primary.kafka;

import com.warehouse.delivery.api.event.DeliveryChangedIntegrationEvent;
import com.warehouse.delivery.application.port.primary.DeliveryHistoryPort;
import com.warehouse.delivery.infrastructure.adapter.primary.mapper.DeliveryHistoryEventMapper;
import com.warehouse.eventoutbox.integration.annotation.IntegrationEventListener;

public class DeliveryHistoryEventListener {

    private final DeliveryHistoryPort deliveryHistoryPort;
    private final DeliveryHistoryEventMapper mapper;

    public DeliveryHistoryEventListener(final DeliveryHistoryPort deliveryHistoryPort,
                                        final DeliveryHistoryEventMapper mapper) {
        this.deliveryHistoryPort = deliveryHistoryPort;
        this.mapper = mapper;
    }

    @IntegrationEventListener(group = "delivery-history")
    public void handle(final DeliveryChangedIntegrationEvent event) {
        this.deliveryHistoryPort.record(this.mapper.map(event));
    }
}
