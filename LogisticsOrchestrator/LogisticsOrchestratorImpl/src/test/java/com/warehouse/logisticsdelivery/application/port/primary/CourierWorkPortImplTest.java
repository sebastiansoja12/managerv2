package com.warehouse.logisticsdelivery.application.port.primary;

import com.warehouse.commonassets.enumeration.DeliveryStatus;
import com.warehouse.commonassets.identificator.DeliveryId;
import com.warehouse.commonassets.identificator.DepartmentId;
import com.warehouse.commonassets.identificator.ShipmentId;
import com.warehouse.commonassets.identificator.SupplierId;
import com.warehouse.logisticsdelivery.application.port.primary.command.CourierWorkFilter;
import com.warehouse.logisticsdelivery.application.port.primary.command.SearchCourierWorkCommand;
import com.warehouse.logisticsdelivery.application.port.primary.result.DeliveryReadItem;
import com.warehouse.logisticsdelivery.application.port.primary.result.DeliveryReadPage;
import com.warehouse.logisticsdelivery.application.port.secondary.DeliveryReadModelRepository;
import com.warehouse.logisticsdelivery.application.service.CourierWorkCalculator;
import com.warehouse.logisticsdelivery.domain.enumeration.CourierWorkState;
import com.warehouse.logisticsdelivery.domain.enumeration.DeliveryLifecycleStatus;
import com.warehouse.logisticsdelivery.domain.enumeration.DeliveryMethod;
import com.warehouse.logisticsdelivery.domain.enumeration.DeliveryTargetType;
import com.warehouse.logisticsdelivery.domain.enumeration.DeliveryType;
import com.warehouse.logisticsdelivery.domain.vo.CourierWorkSummary;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class CourierWorkPortImplTest {

    private static final DepartmentId DEPARTMENT_ID = new DepartmentId(5L);
    private static final SupplierId COURIER_ID = new SupplierId(30L);
    private static final LocalDate TODAY = LocalDate.of(2026, 12, 23);

    private final DeliveryReadModelRepository repository = mock(DeliveryReadModelRepository.class);

    private final CourierWorkPort courierWorkPort = new CourierWorkPortImpl(this.repository,
            new CourierWorkCalculator(this.repository),
            Clock.fixed(Instant.parse("2026-12-23T10:00:00Z"), ZoneOffset.UTC));

    @Test
    void shouldCountWorkPerCourierAndWithoutCourier() {
        when(this.repository.findCourierWork(filter(CourierWorkState.TO_DO)))
                .thenReturn(List.of(item(COURIER_ID), item(COURIER_ID), item(null)));
        when(this.repository.findCourierWork(filter(CourierWorkState.FAILED))).thenReturn(List.of(item(COURIER_ID)));
        when(this.repository.findCourierWork(filter(CourierWorkState.COMPLETED)))
                .thenReturn(List.of(item(new SupplierId(31L))));

        assertThat(this.courierWorkPort.summarize(DEPARTMENT_ID)).containsExactlyInAnyOrder(
                new CourierWorkSummary(COURIER_ID, 2, 1, 0),
                new CourierWorkSummary(null, 1, 0, 0),
                new CourierWorkSummary(new SupplierId(31L), 0, 0, 1));
    }

    @Test
    void shouldSearchCompletedWorkOfTheCurrentDay() {
        final DeliveryReadPage page = new DeliveryReadPage(List.of(item(COURIER_ID)), 1, 25, false);
        when(this.repository.searchCourierWork(filter(CourierWorkState.COMPLETED), COURIER_ID, 1, 25))
                .thenReturn(page);

        assertThat(this.courierWorkPort.search(new SearchCourierWorkCommand(DEPARTMENT_ID, COURIER_ID,
                CourierWorkState.COMPLETED, 1, 25))).isEqualTo(page);
    }

    private CourierWorkFilter filter(final CourierWorkState state) {
        return new CourierWorkFilter(DEPARTMENT_ID, state, TODAY);
    }

    private DeliveryReadItem item(final SupplierId supplierId) {
        return new DeliveryReadItem(new DeliveryId("delivery"), new ShipmentId(10L), DeliveryTargetType.SHIPMENT, "10",
                DeliveryType.OUTBOUND, DeliveryStatus.DEPOT, DeliveryLifecycleStatus.CREATED, DEPARTMENT_ID,
                DEPARTMENT_ID, DEPARTMENT_ID, DeliveryMethod.COURIER, 1, TODAY.atStartOfDay(), null, supplierId,
                DeliveryStatus.DEPOT);
    }
}
