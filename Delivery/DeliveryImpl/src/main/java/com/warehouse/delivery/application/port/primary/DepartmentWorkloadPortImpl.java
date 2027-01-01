package com.warehouse.delivery.application.port.primary;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;

import org.springframework.transaction.annotation.Transactional;

import com.warehouse.commonassets.identificator.DepartmentId;
import com.warehouse.delivery.application.port.secondary.DeliveryRepository;
import com.warehouse.delivery.application.service.DeliveryChangeService;
import com.warehouse.delivery.domain.event.DeliveryModified;

public class DepartmentWorkloadPortImpl implements DepartmentWorkloadPort {

    private final DeliveryRepository deliveryRepository;

    private final DeliveryChangeService deliveryChangeService;

    private final Clock clock;

    public DepartmentWorkloadPortImpl(final DeliveryRepository deliveryRepository,
                                      final DeliveryChangeService deliveryChangeService,
                                      final Clock clock) {
        this.deliveryRepository = deliveryRepository;
        this.deliveryChangeService = deliveryChangeService;
        this.clock = clock;
    }

    @Override
    @Transactional(readOnly = true)
    public long countCreatedForDestination(final DepartmentId departmentId, final LocalDateTime createdFromInclusive,
                                           final LocalDateTime createdToExclusive) {
        return this.deliveryRepository.countCreatedForDestinationBetween(departmentId, createdFromInclusive,
                createdToExclusive);
    }

    @Override
    @Transactional(readOnly = true)
    public long countActiveDeliveries(final DepartmentId departmentId) {
        return this.deliveryRepository.countActiveByDepartment(departmentId);
    }

    @Override
    @Transactional
    public void transferActiveDeliveries(final DepartmentId sourceDepartmentId,
                                         final DepartmentId targetDepartmentId) {
        final Instant requestedAt = this.clock.instant();
        this.deliveryRepository.findActiveByDepartment(sourceDepartmentId).forEach(transferred ->
                this.deliveryChangeService.change(transferred,
                        delivery -> delivery.transferDepartment(sourceDepartmentId, targetDepartmentId, requestedAt),
                        DeliveryModified::new));
    }
}
