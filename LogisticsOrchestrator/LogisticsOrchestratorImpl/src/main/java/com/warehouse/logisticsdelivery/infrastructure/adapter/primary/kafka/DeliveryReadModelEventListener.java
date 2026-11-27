package com.warehouse.logisticsdelivery.infrastructure.adapter.primary.kafka;

import com.warehouse.eventoutbox.integration.annotation.IntegrationEventListener;
import com.warehouse.logisticsdelivery.api.event.DeliveryChangedIntegrationEvent;
import com.warehouse.logisticsdelivery.application.port.primary.DeliveryReadModelPort;
import com.warehouse.logisticsdelivery.infrastructure.adapter.primary.kafka.mapper.DeliveryReadModelEventMapper;
import org.springframework.stereotype.Component;

@Component
public class DeliveryReadModelEventListener {

    private final DeliveryReadModelPort deliveryReadModelPort;
    private final DeliveryReadModelEventMapper mapper = new DeliveryReadModelEventMapper();

    public DeliveryReadModelEventListener(final DeliveryReadModelPort deliveryReadModelPort) {
        this.deliveryReadModelPort = deliveryReadModelPort;
    }

    @IntegrationEventListener(group = "logistics-orchestrator-delivery-read-model")
    public void handle(final DeliveryChangedIntegrationEvent event) {
        this.deliveryReadModelPort.sync(this.mapper.map(event));
    }
}
