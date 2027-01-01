package com.warehouse.delivery.application.port.primary;

import java.time.Clock;
import java.util.List;
import java.util.Objects;

import org.springframework.transaction.annotation.Transactional;

import com.warehouse.commonassets.identificator.SupplierId;
import com.warehouse.delivery.api.exception.DeliveryChangedConcurrentlyException;
import com.warehouse.delivery.application.port.primary.command.AssignAwaitingCourierCommand;
import com.warehouse.delivery.application.port.secondary.DeliveryRepository;
import com.warehouse.delivery.application.service.DeliveryFinder;
import com.warehouse.delivery.domain.enumeration.DeliveryFailure;
import com.warehouse.delivery.domain.event.DeliveryModified;
import com.warehouse.delivery.domain.model.Delivery;
import com.warehouse.delivery.domain.vo.AwaitingCourierDelivery;
import com.warehouse.delivery.domain.vo.AwaitingCourierQuery;
import com.warehouse.eventoutbox.application.port.secondary.DomainEventPublisher;

public class CourierAssignmentPortImpl implements CourierAssignmentPort {

    private final DeliveryFinder deliveryFinder;

    private final DeliveryRepository deliveryRepository;

    private final DomainEventPublisher domainEventPublisher;

    private final Clock clock;

    public CourierAssignmentPortImpl(final DeliveryFinder deliveryFinder,
                                     final DeliveryRepository deliveryRepository,
                                     final DomainEventPublisher domainEventPublisher,
                                     final Clock clock) {
        this.deliveryFinder = deliveryFinder;
        this.deliveryRepository = deliveryRepository;
        this.domainEventPublisher = domainEventPublisher;
        this.clock = clock;
    }

    @Override
    @Transactional(readOnly = true)
    public List<AwaitingCourierDelivery> findAwaitingCourier(final AwaitingCourierQuery query) {
        return this.deliveryRepository.findAwaitingCourier(query);
    }

    @Override
    @Transactional(noRollbackFor = DeliveryChangedConcurrentlyException.class)
    public void assignAwaitingCourier(final AssignAwaitingCourierCommand command) {
        final Delivery delivery = this.deliveryFinder.get(command.deliveryId());
        if (!Objects.equals(delivery.state().version(), command.version())) {
            throw new DeliveryChangedConcurrentlyException(DeliveryFailure.CHANGED_CONCURRENTLY.message());
        }
        delivery.assignAwaitingCourier(command.carrier());
        if (!this.deliveryRepository.assignCourier(delivery)) {
            throw new DeliveryChangedConcurrentlyException(DeliveryFailure.CHANGED_CONCURRENTLY.message());
        }
        this.domainEventPublisher.publish(new DeliveryModified(delivery.snapshot(), this.clock.instant()));
    }

    @Override
    @Transactional(readOnly = true)
    public long countActiveDeliveries(final SupplierId supplierId) {
        return this.deliveryRepository.countActiveBySupplier(supplierId);
    }
}
