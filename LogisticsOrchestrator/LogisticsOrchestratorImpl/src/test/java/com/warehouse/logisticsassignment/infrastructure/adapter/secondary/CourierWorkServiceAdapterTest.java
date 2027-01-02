package com.warehouse.logisticsassignment.infrastructure.adapter.secondary;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import com.warehouse.commonassets.enumeration.DeliveryStatus;
import com.warehouse.commonassets.enumeration.delivery.CourierWorkState;
import com.warehouse.commonassets.enumeration.delivery.DeliveryAttemptResult;
import com.warehouse.commonassets.enumeration.delivery.DeliveryStepStatus;
import com.warehouse.commonassets.enumeration.delivery.DeliveryTargetType;
import com.warehouse.commonassets.identificator.DeliveryId;
import com.warehouse.commonassets.identificator.DepartmentId;
import com.warehouse.commonassets.identificator.ShipmentId;
import com.warehouse.commonassets.identificator.SupplierId;
import com.warehouse.commonassets.identificator.VehicleId;
import com.warehouse.delivery.api.CourierWorkApiService;
import com.warehouse.delivery.api.dto.CourierTransferDto;
import com.warehouse.delivery.api.dto.CourierWorkItemDto;
import com.warehouse.delivery.api.dto.CourierWorkPageDto;
import com.warehouse.delivery.api.dto.CourierWorkQueryDto;
import com.warehouse.delivery.api.dto.CourierWorkSummaryDto;
import com.warehouse.delivery.api.dto.DeliveryDto;
import com.warehouse.delivery.api.dto.DeliveryTargetDto;
import com.warehouse.logisticsassignment.application.port.primary.command.CourierWorkFilter;
import com.warehouse.logisticsassignment.application.port.primary.command.ReassignCourierWorkCommand;
import com.warehouse.logisticsassignment.application.port.primary.result.DeliveryReadItem;
import com.warehouse.logisticsassignment.application.port.primary.result.DeliveryReadPage;
import com.warehouse.logisticsassignment.application.port.secondary.CourierWorkServicePort;
import com.warehouse.logisticsassignment.domain.enumeration.DeliveryLifecycleStatus;
import com.warehouse.logisticsassignment.domain.enumeration.DeliveryMethod;
import com.warehouse.logisticsassignment.domain.enumeration.DeliveryType;
import com.warehouse.logisticsassignment.domain.vo.CourierWorkSummary;
import com.warehouse.logisticsassignment.infrastructure.adapter.secondary.mapper.CourierWorkMapper;

class CourierWorkServiceAdapterTest {

    private static final DepartmentId ORIGIN = new DepartmentId(4L);
    private static final DepartmentId DESTINATION = new DepartmentId(5L);
    private static final SupplierId COURIER_ID = new SupplierId(30L);
    private static final SupplierId NEXT_COURIER_ID = new SupplierId(31L);
    private static final VehicleId VEHICLE_ID = new VehicleId(6L);
    private static final VehicleId NEXT_VEHICLE_ID = new VehicleId(7L);
    private static final LocalDate TODAY = LocalDate.of(2026, 12, 23);
    private static final LocalDateTime CREATED_AT = TODAY.atTime(8, 0);
    private static final LocalDateTime CLOSED_AT = TODAY.atTime(12, 0);
    private static final DeliveryId DELIVERY_ID = new DeliveryId("d-1");

    private final CourierWorkApiService courierWorkApiService = mock(CourierWorkApiService.class);
    private final CourierWorkServicePort courierWorkServicePort =
            new CourierWorkServiceAdapter(courierWorkApiService, new CourierWorkMapper());

    @Test
    void shouldReturnSummaries() {
        when(courierWorkApiService.findCourierWorkSummaries(DESTINATION, TODAY)).thenReturn(List.of(
                new CourierWorkSummaryDto(COURIER_ID, 1, 2, 3), new CourierWorkSummaryDto(null, 4, 0, 0)));

        assertThat(courierWorkServicePort.summarize(DESTINATION, TODAY)).containsExactly(
                new CourierWorkSummary(COURIER_ID, 1, 2, 3), new CourierWorkSummary(null, 4, 0, 0));
    }

    @Test
    void shouldReturnPageWithAllFieldsUnderOldNames() {
        when(courierWorkApiService.findCourierWork(new CourierWorkQueryDto(DESTINATION, CourierWorkState.COMPLETED,
                TODAY, COURIER_ID, 1, 25))).thenReturn(new CourierWorkPageDto(List.of(item(
                new DeliveryTargetDto(DeliveryTargetType.SHIPMENT, "10"),
                com.warehouse.commonassets.enumeration.delivery.DeliveryStatus.CLOSED,
                com.warehouse.commonassets.enumeration.delivery.DeliveryMethod.COURIER,
                DeliveryStepStatus.DELIVERED, null)), 1, 25, true));

        assertThat(courierWorkServicePort.search(new CourierWorkFilter(DESTINATION, CourierWorkState.COMPLETED,
                TODAY), COURIER_ID, 1, 25)).isEqualTo(new DeliveryReadPage(List.of(new DeliveryReadItem(DELIVERY_ID,
                new ShipmentId(10L), com.warehouse.logisticsassignment.domain.enumeration.DeliveryTargetType.SHIPMENT,
                "10", DeliveryType.OUTBOUND, DeliveryStatus.DELIVERED, DeliveryLifecycleStatus.COMPLETED, ORIGIN,
                DESTINATION, DESTINATION, DeliveryMethod.COURIER, 3, CREATED_AT, CLOSED_AT, COURIER_ID,
                DeliveryStatus.DELIVERED)), 1, 25, true));
    }

    @ParameterizedTest
    @CsvSource(nullValues = "NULL", value = {
            "CREATED,CREATED,NULL,CREATED,DEPOT,DEPOT",
            "IN_PROGRESS,COLLECTED,NULL,MODIFIED,DEPOT,DEPOT",
            "IN_PROGRESS,ACCEPTED,NULL,MODIFIED,DEPOT,DEPOT",
            "IN_PROGRESS,OUT_FOR_DELIVERY,NULL,MODIFIED,DELIVERY,DELIVERY",
            "IN_PROGRESS,ATTEMPT_FAILED,REJECTED,MODIFIED,REJECTED,REJECTED",
            "IN_PROGRESS,ATTEMPT_FAILED,RECIPIENT_UNAVAILABLE,MODIFIED,UNAVAILABLE,UNAVAILABLE",
            "IN_PROGRESS,UNKNOWN,NULL,MODIFIED,UNKNOWN,UNKNOWN",
            "CLOSED,DELIVERED,NULL,COMPLETED,DELIVERED,DELIVERED",
            "CANCELED,ACCEPTED,NULL,CANCELED,DEPOT,DEPOT"})
    void shouldTranslateStatusesToOldNames(
            final com.warehouse.commonassets.enumeration.delivery.DeliveryStatus status,
            final DeliveryStepStatus lastStepStatus, final DeliveryAttemptResult attemptResult,
            final DeliveryLifecycleStatus lifecycleStatus, final DeliveryStatus deliveryStatus,
            final DeliveryStatus lastDeliveryStatus) {
        final DeliveryReadItem item = search(item(new DeliveryTargetDto(DeliveryTargetType.SHIPMENT, "10"), status,
                com.warehouse.commonassets.enumeration.delivery.DeliveryMethod.COURIER, lastStepStatus,
                attemptResult));

        assertThat(item.status()).isEqualTo(lifecycleStatus);
        assertThat(item.deliveryStatus()).isEqualTo(deliveryStatus);
        assertThat(item.lastStepStatus()).isEqualTo(lastDeliveryStatus);
    }

    @Test
    void shouldReturnPalletWithoutShipmentAndMethod() {
        final DeliveryReadItem item = search(item(new DeliveryTargetDto(DeliveryTargetType.PALLET, "PAL-1"),
                com.warehouse.commonassets.enumeration.delivery.DeliveryStatus.IN_PROGRESS,
                com.warehouse.commonassets.enumeration.delivery.DeliveryMethod.DEPARTMENT,
                DeliveryStepStatus.COLLECTED, null));

        assertThat(item.targetType())
                .isEqualTo(com.warehouse.logisticsassignment.domain.enumeration.DeliveryTargetType.PALLET);
        assertThat(item.targetId()).isEqualTo("PAL-1");
        assertThat(item.shipmentId()).isNull();
        assertThat(item.method()).isNull();
    }

    @Test
    void shouldReturnOnlyDeliveriesWithChangedCourierOrVehicle() {
        final DeliveryId vehicleChanged = new DeliveryId("d-2");
        final DeliveryId unchanged = new DeliveryId("d-3");
        final List<DeliveryId> deliveryIds = List.of(DELIVERY_ID, vehicleChanged, unchanged);
        when(courierWorkApiService.findDeliveries(deliveryIds))
                .thenReturn(List.of(delivery(DELIVERY_ID, COURIER_ID, VEHICLE_ID),
                        delivery(vehicleChanged, NEXT_COURIER_ID, VEHICLE_ID),
                        delivery(unchanged, null, null)))
                .thenReturn(List.of(delivery(DELIVERY_ID, NEXT_COURIER_ID, NEXT_VEHICLE_ID),
                        delivery(vehicleChanged, NEXT_COURIER_ID, NEXT_VEHICLE_ID),
                        delivery(unchanged, null, null)));

        assertThat(courierWorkServicePort.reassign(new ReassignCourierWorkCommand(deliveryIds, COURIER_ID,
                NEXT_COURIER_ID, NEXT_VEHICLE_ID))).containsExactly(DELIVERY_ID, vehicleChanged);

        verify(courierWorkApiService).transferToCourier(new CourierTransferDto(deliveryIds, COURIER_ID,
                NEXT_COURIER_ID, NEXT_VEHICLE_ID));
    }

    private DeliveryReadItem search(final CourierWorkItemDto item) {
        when(courierWorkApiService.findCourierWork(any()))
                .thenReturn(new CourierWorkPageDto(List.of(item), 0, 25, false));
        return courierWorkServicePort.search(new CourierWorkFilter(DESTINATION, CourierWorkState.TO_DO, TODAY), null,
                0, 25).items().getFirst();
    }

    private static CourierWorkItemDto item(
            final DeliveryTargetDto target,
            final com.warehouse.commonassets.enumeration.delivery.DeliveryStatus status,
            final com.warehouse.commonassets.enumeration.delivery.DeliveryMethod method,
            final DeliveryStepStatus lastStepStatus, final DeliveryAttemptResult attemptResult) {
        return new CourierWorkItemDto(DELIVERY_ID, target, status, ORIGIN, DESTINATION, DESTINATION, method, 3,
                CREATED_AT, CLOSED_AT, COURIER_ID, lastStepStatus, attemptResult);
    }

    private static DeliveryDto delivery(final DeliveryId deliveryId, final SupplierId supplierId,
                                        final VehicleId vehicleId) {
        return new DeliveryDto(deliveryId, new DeliveryTargetDto(DeliveryTargetType.SHIPMENT, "10"),
                com.warehouse.commonassets.enumeration.delivery.DeliveryStatus.IN_PROGRESS, null, null, DESTINATION,
                supplierId, vehicleId, null, CREATED_AT, null, List.of());
    }
}
