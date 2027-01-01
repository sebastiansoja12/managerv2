package com.warehouse.delivery.application.port.primary;

import static com.warehouse.delivery.domain.model.DeliveryFixture.*;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.Clock;
import java.time.ZoneOffset;
import java.util.List;

import org.junit.jupiter.api.Test;

import com.warehouse.commonassets.identificator.DepartmentId;
import com.warehouse.delivery.application.port.secondary.DeliveryRepository;
import com.warehouse.delivery.application.service.DeliveryChangeService;
import com.warehouse.delivery.application.service.DeliveryFinder;
import com.warehouse.delivery.domain.event.DeliveryModified;
import com.warehouse.delivery.domain.model.Delivery;
import com.warehouse.eventoutbox.application.port.secondary.DomainEventPublisher;

class DepartmentWorkloadPortImplTest {

    private static final DepartmentId TARGET = new DepartmentId(8L);

    private final DeliveryRepository deliveryRepository = mock(DeliveryRepository.class);
    private final DomainEventPublisher domainEventPublisher = mock(DomainEventPublisher.class);
    private final DepartmentWorkloadPort departmentWorkloadPort = new DepartmentWorkloadPortImpl(deliveryRepository,
            new DeliveryChangeService(new DeliveryFinder(deliveryRepository), deliveryRepository,
                    domainEventPublisher), Clock.fixed(STEP_REQUESTED_AT, ZoneOffset.UTC));

    @Test
    void shouldCountDeliveriesOfDepartment() {
        when(deliveryRepository.countActiveByDepartment(DESTINATION)).thenReturn(3L);
        when(deliveryRepository.countCreatedForDestinationBetween(DESTINATION, CREATED_AT, OCCURRED_AT))
                .thenReturn(7L);

        assertThat(departmentWorkloadPort.countActiveDeliveries(DESTINATION)).isEqualTo(3L);
        assertThat(departmentWorkloadPort.countCreatedForDestination(DESTINATION, CREATED_AT, OCCURRED_AT))
                .isEqualTo(7L);
    }

    @Test
    void shouldTransferActiveDeliveriesToTargetDepartment() {
        final Delivery created = shipmentDelivery();
        final Delivery inProgress = failedDelivery();
        when(deliveryRepository.findActiveByDepartment(DESTINATION)).thenReturn(List.of(created, inProgress));

        departmentWorkloadPort.transferActiveDeliveries(DESTINATION, TARGET);

        assertThat(List.of(created, inProgress)).allSatisfy(delivery -> {
            assertThat(delivery.snapshot().origin().departmentId()).isEqualTo(ORIGIN);
            assertThat(delivery.snapshot().destination().departmentId()).isEqualTo(TARGET);
        });
        verify(deliveryRepository, times(2)).createOrUpdate(any(Delivery.class));
        verify(domainEventPublisher, times(2)).publish(any(DeliveryModified.class));
    }
}
