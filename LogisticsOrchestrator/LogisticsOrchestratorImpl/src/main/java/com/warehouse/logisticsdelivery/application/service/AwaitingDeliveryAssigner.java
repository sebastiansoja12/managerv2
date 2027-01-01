package com.warehouse.logisticsdelivery.application.service;

import com.warehouse.eventoutbox.application.port.secondary.DomainEventPublisher;
import com.warehouse.logisticsdelivery.application.port.secondary.AssignmentCandidate;
import com.warehouse.logisticsdelivery.application.port.secondary.DeliveryRepository;
import com.warehouse.logisticsdelivery.domain.event.DeliveryModified;
import com.warehouse.logisticsdelivery.domain.model.Delivery;
import com.warehouse.logisticsdelivery.domain.vo.Courier;

import java.time.Clock;
import java.util.Objects;

public class AwaitingDeliveryAssigner {

    private final DeliveryRepository deliveryRepository;

    private final DomainEventPublisher domainEventPublisher;

    private final Clock clock;

    public AwaitingDeliveryAssigner(final DeliveryRepository deliveryRepository,
                                    final DomainEventPublisher domainEventPublisher,
                                    final Clock clock) {
        this.deliveryRepository = deliveryRepository;
        this.domainEventPublisher = domainEventPublisher;
        this.clock = clock;
    }

    public boolean assign(final AssignmentCandidate candidate, final Courier courier) {
        return this.deliveryRepository.findById(candidate.deliveryId())
                .filter(delivery -> Objects.equals(delivery.getVersion(), candidate.version()))
                .map(delivery -> assign(delivery, courier))
                .orElse(false);
    }

    private boolean assign(final Delivery delivery, final Courier courier) {
        delivery.assignCourier(courier.supplierId(), courier.vehicleId());
        if (!this.deliveryRepository.assignCourier(delivery)) {
            return false;
        }
        this.domainEventPublisher.publish(new DeliveryModified(delivery.snapshot(), this.clock.instant()));
        return true;
    }
}
