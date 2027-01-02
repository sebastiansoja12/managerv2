package com.warehouse.logisticsassignment.application.service;

import com.warehouse.logisticsassignment.application.port.secondary.AssignmentCandidate;
import static com.warehouse.logisticsassignment.CourierAssignmentFixture.ARRIVED_AT;
import static com.warehouse.logisticsassignment.CourierAssignmentFixture.WARSAW;
import static com.warehouse.logisticsassignment.CourierAssignmentFixture.awaitingCourierAtDestination;
import static com.warehouse.logisticsassignment.CourierAssignmentFixture.inTransit;
import static com.warehouse.logisticsassignment.CourierAssignmentFixture.DESTINATION_DEPARTMENT_ID;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyCollection;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.time.Clock;
import java.time.Instant;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Stream;

import org.junit.jupiter.api.Test;

import com.warehouse.commonassets.enumeration.delivery.CourierAssignmentDateField;
import com.warehouse.commonassets.enumeration.delivery.DeliveryTargetType;
import com.warehouse.commonassets.identificator.DeliveryId;
import com.warehouse.commonassets.identificator.ShipmentId;
import com.warehouse.commonassets.identificator.SupplierId;
import com.warehouse.commonassets.identificator.VehicleId;
import com.warehouse.delivery.api.CourierAssignmentApiService;
import com.warehouse.delivery.api.dto.AssignmentPositionDto;
import com.warehouse.delivery.api.dto.AwaitingCourierDeliveryDto;
import com.warehouse.delivery.api.dto.CourierAssignmentDto;
import com.warehouse.delivery.api.dto.DeliveryTargetDto;
import com.warehouse.delivery.api.exception.DeliveryChangedConcurrentlyException;
import com.warehouse.logisticsassignment.application.port.secondary.AwaitingCourierQuery;
import com.warehouse.logisticsassignment.application.port.secondary.AwaitingDeliveryServicePort;
import com.warehouse.logisticsassignment.application.port.secondary.ShipmentServicePort;
import com.warehouse.logisticsassignment.domain.model.CourierRoster;
import com.warehouse.logisticsassignment.domain.vo.AssignmentRunSummary;
import com.warehouse.logisticsassignment.domain.vo.Courier;
import com.warehouse.logisticsassignment.domain.vo.DeliveryTimeRange;
import com.warehouse.logisticsassignment.infrastructure.adapter.secondary.AwaitingDeliveryServiceAdapter;
import com.warehouse.logisticsassignment.infrastructure.adapter.secondary.mapper.AssignmentCandidateMapper;

class CourierAssignmentScenarioTest {

    private static final Clock CLOCK = Clock.fixed(Instant.parse("2026-11-24T13:00:00Z"), WARSAW);
    private static final Courier FIRST_COURIER = new Courier(new SupplierId(11L), new VehicleId(21L),
            Set.of("40-001", "40-002"), 2);
    private static final Courier SECOND_COURIER = new Courier(new SupplierId(12L), new VehicleId(22L),
            Set.of("40-002"), 1);
    private static final DeliveryId CHANGED_CONCURRENTLY = new DeliveryId("d-3");
    private static final Map<ShipmentId, String> POSTAL_CODES = Map.of(
            new ShipmentId(1L), "40-002",
            new ShipmentId(2L), "40-002",
            new ShipmentId(3L), "40-001",
            new ShipmentId(4L), "40-001",
            new ShipmentId(5L), "40-002",
            new ShipmentId(6L), " ");

    private final Map<DeliveryId, SupplierId> assignments = new HashMap<>();
    private final List<AssignmentCandidate> deliveries = List.of(
            awaitingCourierAtDestination("d-1", new ShipmentId(1L)),
            awaitingCourierAtDestination("d-2", new ShipmentId(2L)),
            awaitingCourierAtDestination("d-3", new ShipmentId(3L)),
            awaitingCourierAtDestination("d-4", new ShipmentId(4L)),
            awaitingCourierAtDestination("d-5", new ShipmentId(5L)),
            awaitingCourierAtDestination("d-6", new ShipmentId(6L)),
            inTransit("d-7", new ShipmentId(7L)));

    @Test
    void shouldBalanceCouriersByPostalCodeAndSkipPallet() {
        final AssignmentRunSummary summary = assign(deliveryService());

        assertThat(assignments).isEqualTo(Map.of(
                new DeliveryId("d-1"), FIRST_COURIER.supplierId(),
                new DeliveryId("d-2"), SECOND_COURIER.supplierId(),
                new DeliveryId("d-4"), FIRST_COURIER.supplierId()));
        assertThat(summary).isEqualTo(new AssignmentRunSummary(deliveries.size() + 1, 6, 3, 1, 1, 1, 1, 0, 1));
    }

    private AssignmentRunSummary assign(final AwaitingDeliveryServicePort awaitingDeliveryServicePort) {
        final ShipmentServicePort shipmentServicePort = mock(ShipmentServicePort.class);
        when(shipmentServicePort.findRecipientPostalCodes(anyCollection())).thenReturn(POSTAL_CODES);
        return new AssignmentBatchAssigner(awaitingDeliveryServicePort, shipmentServicePort, CLOCK).assign(
                awaitingDeliveryServicePort.findAwaitingCourier(new AwaitingCourierQuery(DESTINATION_DEPARTMENT_ID,
                        CourierAssignmentDateField.DESTINATION_ARRIVAL,
                        new DeliveryTimeRange(ARRIVED_AT.minusDays(1), ARRIVED_AT.plusDays(1)), null, 100)),
                null, 100, new CourierRoster(List.of(FIRST_COURIER, SECOND_COURIER), Map.of())).summary();
    }

    private AwaitingDeliveryServicePort deliveryService() {
        final CourierAssignmentApiService courierAssignmentApiService = mock(CourierAssignmentApiService.class);
        when(courierAssignmentApiService.findAwaitingCourier(any())).thenReturn(Stream.concat(
                Stream.of(awaiting(new DeliveryId("d-0"), new DeliveryTargetDto(DeliveryTargetType.PALLET, "PAL-1"),
                        true)),
                deliveries.stream().map(delivery -> awaiting(delivery.deliveryId(),
                        new DeliveryTargetDto(DeliveryTargetType.SHIPMENT,
                                delivery.shipmentId().getValue().toString()),
                        delivery.awaitingCourier()))).toList());
        doAnswer(invocation -> {
            final CourierAssignmentDto assignment = invocation.getArgument(0);
            if (CHANGED_CONCURRENTLY.equals(assignment.deliveryId())) {
                throw new DeliveryChangedConcurrentlyException("Delivery was changed in the meantime");
            }
            assignments.put(assignment.deliveryId(), assignment.supplierId());
            return null;
        }).when(courierAssignmentApiService).assignAwaitingCourier(any());
        return new AwaitingDeliveryServiceAdapter(courierAssignmentApiService, new AssignmentCandidateMapper());
    }

    private static AwaitingCourierDeliveryDto awaiting(final DeliveryId deliveryId, final DeliveryTargetDto target,
                                                       final boolean atDestination) {
        return new AwaitingCourierDeliveryDto(deliveryId, target, 1L, atDestination, atDestination,
                new AssignmentPositionDto(ARRIVED_AT, deliveryId));
    }
}
