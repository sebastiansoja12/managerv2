package com.warehouse.logisticsdelivery.application.service;

import com.warehouse.commonassets.identificator.DepartmentId;
import com.warehouse.eventoutbox.application.port.secondary.DomainEventPublisher;
import com.warehouse.logisticsdelivery.application.port.secondary.DeliveryRepository;
import com.warehouse.logisticsdelivery.domain.event.DeliveryModified;
import com.warehouse.logisticsdelivery.domain.exception.DeliveryModificationException;
import com.warehouse.logisticsdelivery.domain.model.Delivery;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Instant;
import java.util.Objects;

public class DepartmentDeliveryTransferrer {

    private static final Logger log = LoggerFactory.getLogger(DepartmentDeliveryTransferrer.class);

    private final DeliveryRepository deliveryRepository;

    private final DomainEventPublisher domainEventPublisher;

    public DepartmentDeliveryTransferrer(final DeliveryRepository deliveryRepository,
                                         final DomainEventPublisher domainEventPublisher) {
        this.deliveryRepository = deliveryRepository;
        this.domainEventPublisher = domainEventPublisher;
    }

    public void transfer(final DepartmentId sourceDepartmentId, final DepartmentId targetDepartmentId) {
        for (final Delivery delivery : this.deliveryRepository.findActiveByDepartment(sourceDepartmentId)) {
            final DepartmentId originDepartmentId = Objects.equals(delivery.getOriginDepartmentId(),
                    sourceDepartmentId) ? targetDepartmentId : delivery.getOriginDepartmentId();
            final DepartmentId destinationDepartmentId = Objects.equals(delivery.getDestinationDepartmentId(),
                    sourceDepartmentId) ? targetDepartmentId : delivery.getDestinationDepartmentId();
            try {
                delivery.changeRoute(originDepartmentId, destinationDepartmentId, delivery.getPickupMethod(),
                        delivery.getPickupPointId(), delivery.getDeliveryPickupPointId());
                this.deliveryRepository.createOrUpdate(delivery);
                this.domainEventPublisher.publish(new DeliveryModified(delivery.snapshot(), Instant.now()));
            } catch (final DeliveryModificationException exception) {
                log.warn("Delivery {} was not transferred from department {} to {}: {}",
                        delivery.getDeliveryId().getId(), sourceDepartmentId.getValue(),
                        targetDepartmentId.getValue(), exception.getMessage());
            }
        }
    }
}
