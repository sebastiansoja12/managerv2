package com.warehouse.delivery.application.listener;

import com.warehouse.delivery.application.port.primary.DeliveryHistoryPort;
import com.warehouse.delivery.application.port.primary.DeliveryReadModelPort;
import com.warehouse.delivery.domain.event.DeliveryChanged;
import com.warehouse.delivery.domain.vo.DeliveryReadModelSnapshot;
import org.springframework.context.event.EventListener;

public class DeliveryChangeListener {

    private final DeliveryHistoryPort deliveryHistoryPort;

    private final DeliveryReadModelPort deliveryReadModelPort;

    public DeliveryChangeListener(final DeliveryHistoryPort deliveryHistoryPort,
                                  final DeliveryReadModelPort deliveryReadModelPort) {
        this.deliveryHistoryPort = deliveryHistoryPort;
        this.deliveryReadModelPort = deliveryReadModelPort;
    }

    @EventListener
    public void handle(final DeliveryChanged event) {
        this.deliveryHistoryPort.record(event);
        this.deliveryReadModelPort.sync(new DeliveryReadModelSnapshot(event.getSnapshot(), event.getTimestamp()));
    }
}
