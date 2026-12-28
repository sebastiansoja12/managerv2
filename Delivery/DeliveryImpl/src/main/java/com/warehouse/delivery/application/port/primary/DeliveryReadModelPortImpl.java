package com.warehouse.delivery.application.port.primary;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

import com.warehouse.delivery.application.port.primary.command.SearchDeliveriesCommand;
import com.warehouse.delivery.application.port.primary.result.DeliveryReadPage;
import com.warehouse.delivery.application.port.secondary.DeliveryReadModelRepository;
import com.warehouse.delivery.application.port.secondary.DeliveryRepository;
import com.warehouse.delivery.domain.event.DeliveryReadModelRebuilt;
import com.warehouse.delivery.domain.model.Delivery;
import com.warehouse.delivery.domain.vo.DeliveryReadModelSnapshot;
import com.warehouse.eventoutbox.application.port.secondary.DomainEventPublisher;
import org.springframework.transaction.annotation.Transactional;

public class DeliveryReadModelPortImpl implements DeliveryReadModelPort {

    private final DeliveryRepository deliveryRepository;

    private final DeliveryReadModelRepository deliveryReadModelRepository;

    private final DomainEventPublisher domainEventPublisher;

    private final Clock clock;

    public DeliveryReadModelPortImpl(final DeliveryRepository deliveryRepository,
                                     final DeliveryReadModelRepository deliveryReadModelRepository,
                                     final DomainEventPublisher domainEventPublisher,
                                     final Clock clock) {
        this.deliveryRepository = deliveryRepository;
        this.deliveryReadModelRepository = deliveryReadModelRepository;
        this.domainEventPublisher = domainEventPublisher;
        this.clock = clock;
    }

    @Override
    @Transactional
    public void sync(final DeliveryReadModelSnapshot delivery) {
        this.deliveryReadModelRepository.sync(delivery);
    }

    @Override
    @Transactional
    public int syncReadModels(final LocalDate dateFrom, final LocalDate dateTo) {
        final Instant readAt = this.clock.instant();
        final List<Delivery> deliveries = this.deliveryRepository.findAllCreatedBetween(dateFrom.atStartOfDay(),
                dateTo.plusDays(1).atStartOfDay());
        deliveries.stream()
                .map(Delivery::snapshot)
                .forEach(delivery -> {
                    this.deliveryReadModelRepository.sync(new DeliveryReadModelSnapshot(delivery, readAt));
                    this.domainEventPublisher.publish(new DeliveryReadModelRebuilt(delivery, readAt));
                });
        return deliveries.size();
    }

    @Override
    @Transactional(readOnly = true)
    public DeliveryReadPage search(final SearchDeliveriesCommand command) {
        return this.deliveryReadModelRepository.search(command);
    }
}
