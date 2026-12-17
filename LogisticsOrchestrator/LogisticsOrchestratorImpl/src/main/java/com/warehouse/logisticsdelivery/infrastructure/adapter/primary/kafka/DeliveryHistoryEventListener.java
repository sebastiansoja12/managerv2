package com.warehouse.logisticsdelivery.infrastructure.adapter.primary.kafka;

import com.warehouse.eventoutbox.integration.annotation.IntegrationEventListener;
import com.warehouse.logisticsdelivery.api.event.DeliveryChangedIntegrationEvent;
import com.warehouse.logisticsdelivery.application.port.primary.DeliveryHistoryPort;
import com.warehouse.logisticsdelivery.infrastructure.adapter.primary.kafka.mapper.DeliveryHistoryEventMapper;
import org.springframework.stereotype.Component;

@Component
public class DeliveryHistoryEventListener {

    private final DeliveryHistoryPort deliveryHistoryPort;
    private final DeliveryHistoryEventMapper mapper = new DeliveryHistoryEventMapper();

    public DeliveryHistoryEventListener(final DeliveryHistoryPort deliveryHistoryPort) {
        this.deliveryHistoryPort = deliveryHistoryPort;
    }

    @IntegrationEventListener(group = "logistics-orchestrator-delivery-history")
    public void handle(final DeliveryChangedIntegrationEvent event) {
        this.deliveryHistoryPort.create(this.mapper.map(event));
    }
}
