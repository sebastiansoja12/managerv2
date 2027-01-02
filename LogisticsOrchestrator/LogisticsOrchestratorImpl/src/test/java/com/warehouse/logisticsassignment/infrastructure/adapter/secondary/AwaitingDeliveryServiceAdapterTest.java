package com.warehouse.logisticsassignment.infrastructure.adapter.secondary;

import static com.warehouse.logisticsassignment.CourierAssignmentFixture.ARRIVED_AT;
import static com.warehouse.logisticsassignment.CourierAssignmentFixture.CREATED_AT;
import static com.warehouse.logisticsassignment.CourierAssignmentFixture.KATOWICE_COURIER;
import static com.warehouse.logisticsassignment.CourierAssignmentFixture.DESTINATION_DEPARTMENT_ID;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.Test;

import com.warehouse.commonassets.enumeration.delivery.CourierAssignmentDateField;
import com.warehouse.commonassets.enumeration.delivery.DeliveryTargetType;
import com.warehouse.commonassets.identificator.DeliveryId;
import com.warehouse.commonassets.identificator.ShipmentId;
import com.warehouse.delivery.api.CourierAssignmentApiService;
import com.warehouse.delivery.api.dto.AssignmentPositionDto;
import com.warehouse.delivery.api.dto.AwaitingCourierDeliveryDto;
import com.warehouse.delivery.api.dto.AwaitingCourierQueryDto;
import com.warehouse.delivery.api.dto.CourierAssignmentDto;
import com.warehouse.delivery.api.dto.DeliveryTargetDto;
import com.warehouse.delivery.api.exception.DeliveryChangedConcurrentlyException;
import com.warehouse.logisticsassignment.application.port.secondary.AssignmentCandidate;
import com.warehouse.logisticsassignment.application.port.secondary.AwaitingCourierQuery;
import com.warehouse.logisticsassignment.application.port.secondary.AwaitingDeliveryServicePort;
import com.warehouse.logisticsassignment.domain.vo.DeliveryAssignmentCursor;
import com.warehouse.logisticsassignment.domain.vo.DeliveryTimeRange;
import com.warehouse.logisticsassignment.infrastructure.adapter.secondary.mapper.AssignmentCandidateMapper;

class AwaitingDeliveryServiceAdapterTest {

    private static final DeliveryId DELIVERY_ID = new DeliveryId("d-1");
    private static final DeliveryId PALLET_DELIVERY_ID = new DeliveryId("d-2");
    private static final AssignmentCandidate CANDIDATE = new AssignmentCandidate(DELIVERY_ID, new ShipmentId(7L), 3L,
            true, true, new DeliveryAssignmentCursor(ARRIVED_AT, DELIVERY_ID));
    private static final CourierAssignmentDto ASSIGNMENT = new CourierAssignmentDto(DELIVERY_ID, 3L,
            KATOWICE_COURIER.supplierId(), KATOWICE_COURIER.vehicleId());

    private final CourierAssignmentApiService courierAssignmentApiService = mock(CourierAssignmentApiService.class);
    private final AwaitingDeliveryServicePort awaitingDeliveryServicePort = new AwaitingDeliveryServiceAdapter(
            courierAssignmentApiService, new AssignmentCandidateMapper());

    @Test
    void shouldReturnCandidatesAndKeepPalletAsNotAwaitingCourier() {
        when(courierAssignmentApiService.findAwaitingCourier(new AwaitingCourierQueryDto(DESTINATION_DEPARTMENT_ID,
                CourierAssignmentDateField.CREATION, CREATED_AT, ARRIVED_AT,
                new AssignmentPositionDto(CREATED_AT, PALLET_DELIVERY_ID), 2))).thenReturn(List.of(
                awaiting(DELIVERY_ID, DeliveryTargetType.SHIPMENT, "7"),
                awaiting(PALLET_DELIVERY_ID, DeliveryTargetType.PALLET, "PAL-1")));

        assertThat(awaitingDeliveryServicePort.findAwaitingCourier(new AwaitingCourierQuery(
                DESTINATION_DEPARTMENT_ID, CourierAssignmentDateField.CREATION,
                new DeliveryTimeRange(CREATED_AT, ARRIVED_AT),
                new DeliveryAssignmentCursor(CREATED_AT, PALLET_DELIVERY_ID), 2))).containsExactly(CANDIDATE,
                new AssignmentCandidate(PALLET_DELIVERY_ID, null, 3L, true, false,
                        new DeliveryAssignmentCursor(ARRIVED_AT, PALLET_DELIVERY_ID)));
    }

    @Test
    void shouldAssignCourierOnReadVersion() {
        assertThat(awaitingDeliveryServicePort.assignCourier(CANDIDATE, KATOWICE_COURIER)).isTrue();

        verify(courierAssignmentApiService).assignAwaitingCourier(ASSIGNMENT);
    }

    @Test
    void shouldReportDeliveryChangedConcurrentlyAsNotAssigned() {
        doThrow(new DeliveryChangedConcurrentlyException("Delivery was changed in the meantime"))
                .when(courierAssignmentApiService).assignAwaitingCourier(ASSIGNMENT);

        assertThat(awaitingDeliveryServicePort.assignCourier(CANDIDATE, KATOWICE_COURIER)).isFalse();
    }

    @Test
    void shouldNotHideOtherFailures() {
        doThrow(new IllegalStateException("database")).when(courierAssignmentApiService)
                .assignAwaitingCourier(ASSIGNMENT);

        assertThatThrownBy(() -> awaitingDeliveryServicePort.assignCourier(CANDIDATE, KATOWICE_COURIER))
                .isInstanceOf(IllegalStateException.class);
    }

    @Test
    void shouldCountActiveDeliveriesOfCourier() {
        when(courierAssignmentApiService.countActiveDeliveries(KATOWICE_COURIER.supplierId())).thenReturn(5L);

        assertThat(awaitingDeliveryServicePort.countActiveBySupplier(KATOWICE_COURIER.supplierId())).isEqualTo(5L);
    }

    private static AwaitingCourierDeliveryDto awaiting(final DeliveryId deliveryId, final DeliveryTargetType type,
                                                       final String targetId) {
        return new AwaitingCourierDeliveryDto(deliveryId, new DeliveryTargetDto(type, targetId), 3L, true, true,
                new AssignmentPositionDto(ARRIVED_AT, deliveryId));
    }
}
