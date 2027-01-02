package com.warehouse.logisticsassignment.application.port.primary;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;

import com.warehouse.commonassets.enumeration.delivery.CourierWorkState;
import com.warehouse.commonassets.identificator.DeliveryId;
import com.warehouse.commonassets.identificator.DepartmentId;
import com.warehouse.commonassets.identificator.ShipmentId;
import com.warehouse.commonassets.identificator.SupplierId;
import com.warehouse.commonassets.identificator.TrackingNumber;
import com.warehouse.commonassets.identificator.VehicleId;
import com.warehouse.logisticsassignment.application.port.primary.command.CourierWorkFilter;
import com.warehouse.logisticsassignment.application.port.primary.command.ReassignCourierWorkCommand;
import com.warehouse.logisticsassignment.application.port.primary.command.SearchCourierWorkCommand;
import com.warehouse.logisticsassignment.application.port.primary.result.DeliveryReadPage;
import com.warehouse.logisticsassignment.application.port.secondary.CourierWorkServicePort;
import com.warehouse.logisticsassignment.application.port.secondary.ShipmentServicePort;
import com.warehouse.logisticsassignment.domain.vo.CourierWorkSummary;

class CourierWorkPortImplTest {

    private static final DepartmentId DEPARTMENT_ID = new DepartmentId(5L);
    private static final SupplierId COURIER_ID = new SupplierId(30L);
    private static final LocalDate TODAY = LocalDate.of(2026, 12, 23);

    private final CourierWorkServicePort courierWorkServicePort = mock(CourierWorkServicePort.class);

    private final ShipmentServicePort shipmentServicePort = mock(ShipmentServicePort.class);

    private final CourierWorkPort courierWorkPort = new CourierWorkPortImpl(this.courierWorkServicePort,
            this.shipmentServicePort, Clock.fixed(Instant.parse("2026-12-23T10:00:00Z"), ZoneOffset.UTC));

    @Test
    void shouldSummarizeWorkOfTheCurrentDay() {
        final List<CourierWorkSummary> summaries = List.of(new CourierWorkSummary(COURIER_ID, 2, 1, 0));
        when(this.courierWorkServicePort.summarize(DEPARTMENT_ID, TODAY)).thenReturn(summaries);

        assertThat(this.courierWorkPort.summarize(DEPARTMENT_ID)).isEqualTo(summaries);
    }

    @Test
    void shouldSearchCompletedWorkOfTheCurrentDay() {
        final DeliveryReadPage page = new DeliveryReadPage(List.of(), 1, 25, false);
        when(this.courierWorkServicePort.search(
                new CourierWorkFilter(DEPARTMENT_ID, CourierWorkState.COMPLETED, TODAY), COURIER_ID, 1, 25))
                .thenReturn(page);

        assertThat(this.courierWorkPort.search(new SearchCourierWorkCommand(DEPARTMENT_ID, COURIER_ID,
                CourierWorkState.COMPLETED, 1, 25))).isEqualTo(page);
    }

    @Test
    void shouldReturnReassignedDeliveries() {
        final DeliveryId deliveryId = new DeliveryId("d-1");
        final ReassignCourierWorkCommand command = new ReassignCourierWorkCommand(
                List.of(deliveryId, new DeliveryId("d-2")), COURIER_ID, new SupplierId(31L), new VehicleId(7L));
        when(this.courierWorkServicePort.reassign(command)).thenReturn(List.of(deliveryId));

        assertThat(this.courierWorkPort.reassign(command)).containsExactly(deliveryId);
    }

    @Test
    void shouldFindTrackingNumbers() {
        final ShipmentId shipmentId = new ShipmentId(10L);
        final Map<ShipmentId, TrackingNumber> trackingNumbers = Map.of(shipmentId, new TrackingNumber("TN-10"));
        when(this.shipmentServicePort.findTrackingNumbers(List.of(shipmentId))).thenReturn(trackingNumbers);

        assertThat(this.courierWorkPort.findTrackingNumbers(List.of(shipmentId))).isEqualTo(trackingNumbers);
    }
}
