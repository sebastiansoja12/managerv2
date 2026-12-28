package com.warehouse.delivery.application.service;

import java.time.Instant;
import java.util.function.BiFunction;
import java.util.function.Consumer;

import com.warehouse.commonassets.identificator.DeliveryId;
import com.warehouse.delivery.application.port.secondary.DeliveryRepository;
import com.warehouse.delivery.domain.event.DeliveryChanged;
import com.warehouse.delivery.domain.model.Delivery;
import com.warehouse.delivery.domain.vo.DeliverySnapshot;
import com.warehouse.eventoutbox.application.port.secondary.DomainEventPublisher;

public class DeliveryChangeService {

    private final DeliveryFinder deliveryFinder;

    private final DeliveryRepository deliveryRepository;

    private final DomainEventPublisher domainEventPublisher;

    public DeliveryChangeService(final DeliveryFinder deliveryFinder,
                                 final DeliveryRepository deliveryRepository,
                                 final DomainEventPublisher domainEventPublisher) {
        this.deliveryFinder = deliveryFinder;
        this.deliveryRepository = deliveryRepository;
        this.domainEventPublisher = domainEventPublisher;
    }

    public DeliverySnapshot change(final DeliveryId deliveryId, final Consumer<Delivery> change,
                                   final BiFunction<DeliverySnapshot, Instant, DeliveryChanged> event) {
        final Delivery delivery = this.deliveryFinder.get(deliveryId);
        final DeliverySnapshot previousSnapshot = delivery.snapshot();
        change.accept(delivery);
        return previousSnapshot.equals(delivery.snapshot()) ? previousSnapshot : save(delivery, event);
    }

    public DeliverySnapshot save(final Delivery delivery,
                                 final BiFunction<DeliverySnapshot, Instant, DeliveryChanged> event) {
        this.deliveryRepository.createOrUpdate(delivery);
        final DeliverySnapshot snapshot = delivery.snapshot();
        this.domainEventPublisher.publish(event.apply(snapshot, Instant.now()));
        return snapshot;
    }
}
