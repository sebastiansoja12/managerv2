package com.warehouse.delivery.application.listener;

import org.springframework.context.event.EventListener;

import com.warehouse.delivery.application.port.primary.CourierIntakePort;
import com.warehouse.delivery.domain.event.DeliveryAccepted;
import com.warehouse.delivery.domain.event.DeliveryCompleted;
import com.warehouse.delivery.domain.event.DeliveryModified;

public class CourierIntakeListener {

    private final CourierIntakePort courierIntakePort;

    public CourierIntakeListener(final CourierIntakePort courierIntakePort) {
        this.courierIntakePort = courierIntakePort;
    }

    @EventListener
    public void handle(final DeliveryAccepted event) {
        this.courierIntakePort.recordIntakes(event.getSnapshot());
    }

    @EventListener
    public void handle(final DeliveryCompleted event) {
        this.courierIntakePort.recordIntakes(event.getSnapshot());
    }

    @EventListener
    public void handle(final DeliveryModified event) {
        this.courierIntakePort.recordIntakes(event.getSnapshot());
    }
}
