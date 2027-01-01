package com.warehouse.logisticsdelivery.application.port.primary;

import static com.warehouse.logisticsdelivery.DeliveryFixture.DESTINATION_DEPARTMENT_ID;
import static com.warehouse.logisticsdelivery.DeliveryFixture.ORIGIN_DEPARTMENT_ID;
import static com.warehouse.logisticsdelivery.DeliveryFixture.shipmentDelivery;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.Clock;
import java.util.List;

import org.junit.jupiter.api.Test;

import com.warehouse.commonassets.identificator.DepartmentId;
import com.warehouse.commonassets.identificator.ShipmentId;
import com.warehouse.eventoutbox.application.port.secondary.DomainEventPublisher;
import com.warehouse.logisticsdelivery.application.port.secondary.DeliveryRepository;
import com.warehouse.logisticsdelivery.application.port.secondary.DepartmentCapacityServicePort;
import com.warehouse.logisticsdelivery.application.port.secondary.DepartmentWorkloadServicePort;
import com.warehouse.logisticsdelivery.application.service.DepartmentDeliveryTransferrer;
import com.warehouse.logisticsdelivery.application.service.DepartmentLoadCalculator;
import com.warehouse.logisticsdelivery.domain.event.DeliveryModified;
import com.warehouse.logisticsdelivery.domain.model.Delivery;
import com.warehouse.logisticsdelivery.domain.service.DepartmentCapacityBalancer;
import com.warehouse.logisticsdelivery.infrastructure.adapter.secondary.OldDepartmentWorkloadServiceAdapter;

class DepartmentWorkloadPortImplTest {

    private static final DepartmentId TARGET_DEPARTMENT_ID = new DepartmentId(8L);

    private final DeliveryRepository deliveryRepository = mock(DeliveryRepository.class);
    private final DomainEventPublisher domainEventPublisher = mock(DomainEventPublisher.class);
    private final DepartmentWorkloadServicePort departmentWorkloadServicePort =
            new OldDepartmentWorkloadServiceAdapter(deliveryRepository,
                    new DepartmentDeliveryTransferrer(deliveryRepository, domainEventPublisher));
    private final DepartmentWorkloadPort departmentWorkloadPort = new DepartmentWorkloadPortImpl(
            departmentWorkloadServicePort, new DepartmentLoadCalculator(departmentWorkloadServicePort,
            mock(DepartmentCapacityServicePort.class), new DepartmentCapacityBalancer(), Clock.systemUTC()));

    @Test
    void shouldTransferActiveDeliveriesAndSkipThoseThatCannotBeChanged() {
        final Delivery canceled = shipmentDelivery(new ShipmentId(1L));
        canceled.markAsCanceled();
        final Delivery active = shipmentDelivery(new ShipmentId(2L));
        when(deliveryRepository.findActiveByDepartment(DESTINATION_DEPARTMENT_ID))
                .thenReturn(List.of(canceled, active));

        departmentWorkloadPort.transferActiveDeliveries(DESTINATION_DEPARTMENT_ID, TARGET_DEPARTMENT_ID);

        assertThat(active.getOriginDepartmentId()).isEqualTo(ORIGIN_DEPARTMENT_ID);
        assertThat(active.getDestinationDepartmentId()).isEqualTo(TARGET_DEPARTMENT_ID);
        assertThat(canceled.getDestinationDepartmentId()).isEqualTo(DESTINATION_DEPARTMENT_ID);
        verify(deliveryRepository).createOrUpdate(active);
        verify(domainEventPublisher, times(1)).publish(any(DeliveryModified.class));
    }

    @Test
    void shouldCountActiveDeliveries() {
        when(deliveryRepository.countActiveByDepartment(DESTINATION_DEPARTMENT_ID)).thenReturn(4L);

        assertThat(departmentWorkloadPort.countActiveDeliveries(DESTINATION_DEPARTMENT_ID)).isEqualTo(4L);
    }
}
