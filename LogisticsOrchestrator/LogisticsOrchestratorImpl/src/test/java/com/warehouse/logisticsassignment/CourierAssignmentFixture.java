package com.warehouse.logisticsassignment;

import com.warehouse.logisticsassignment.domain.vo.DeliveryAssignmentCursor;
import com.warehouse.logisticsassignment.application.port.secondary.AssignmentCandidate;
import com.warehouse.commonassets.identificator.DepartmentAssignmentRunId;
import com.warehouse.commonassets.identificator.DeliveryId;
import com.warehouse.commonassets.identificator.DepartmentId;
import com.warehouse.commonassets.identificator.ShipmentId;
import com.warehouse.commonassets.identificator.SupplierId;
import com.warehouse.commonassets.identificator.VehicleId;
import com.warehouse.commonassets.enumeration.delivery.CourierAssignmentDateField;
import com.warehouse.logisticsassignment.domain.enumeration.AssignmentWindowType;
import com.warehouse.logisticsassignment.domain.enumeration.DepartmentAssignmentRunStatus;
import com.warehouse.logisticsassignment.domain.model.DepartmentAssignmentRun;
import com.warehouse.logisticsassignment.domain.vo.Courier;
import com.warehouse.logisticsassignment.domain.vo.AssignmentRunSummary;
import com.warehouse.logisticsassignment.domain.vo.AssignmentWindow;
import com.warehouse.logisticsassignment.domain.vo.DepartmentAssignmentConfig;

import java.time.Duration;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.Set;

public final class CourierAssignmentFixture {

    public static final DepartmentId DESTINATION_DEPARTMENT_ID = new DepartmentId(5L);
    public static final ZoneId WARSAW = ZoneId.of("Europe/Warsaw");
    public static final LocalDateTime CREATED_AT = LocalDateTime.of(2026, 11, 23, 6, 0);
    public static final LocalDateTime ARRIVED_AT = LocalDateTime.of(2026, 11, 24, 9, 15);
    public static final DepartmentAssignmentRunId RUN_ID = new DepartmentAssignmentRunId(
            java.util.UUID.fromString("4b1d7c52-2f0e-4c8a-9d4e-1c7f0a3b9e11"));
    public static final Instant TASK_CREATED_AT = Instant.parse("2026-11-24T13:00:00Z");
    public static final Courier KATOWICE_COURIER = new Courier(new SupplierId(11L), new VehicleId(21L),
            Set.of("40-001", "40-002"), 0);
    public static final Courier SECOND_KATOWICE_COURIER = new Courier(new SupplierId(12L), new VehicleId(22L),
            Set.of("40-002"), 0);

    private CourierAssignmentFixture() {
    }

    public static AssignmentCandidate awaitingCourierAtDestination(final String deliveryId,
                                                                   final ShipmentId shipmentId) {
        return candidate(deliveryId, shipmentId, true, true);
    }

    public static AssignmentCandidate inTransit(final String deliveryId, final ShipmentId shipmentId) {
        return candidate(deliveryId, shipmentId, false, false);
    }

    public static AssignmentCandidate notAwaitingCourier(final String deliveryId, final ShipmentId shipmentId) {
        return candidate(deliveryId, shipmentId, true, false);
    }

    public static DepartmentAssignmentConfig config(final AssignmentWindowType windowType, final LocalTime start,
                                                    final LocalTime end) {
        return new DepartmentAssignmentConfig(DESTINATION_DEPARTMENT_ID, true,
                CourierAssignmentDateField.DESTINATION_ARRIVAL, windowType, start, end, WARSAW, Duration.ofMinutes(5),
                Duration.ofMinutes(15), Duration.ofHours(24), Duration.ofDays(3), 2);
    }

    public static DepartmentAssignmentRun processingRun() {
        return new DepartmentAssignmentRun(RUN_ID, 3L, DESTINATION_DEPARTMENT_ID,
                CourierAssignmentDateField.DESTINATION_ARRIVAL, new AssignmentWindow(
                Instant.parse("2026-11-24T07:00:00Z"), Instant.parse("2026-11-24T11:00:00Z"),
                Instant.parse("2026-11-21T13:00:00Z")), 2, DepartmentAssignmentRunStatus.PROCESSING, null, null,
                null, 0, "worker-1", Instant.parse("2026-11-24T13:05:00Z"), AssignmentRunSummary.empty(), null,
                TASK_CREATED_AT, TASK_CREATED_AT);
    }

    private static AssignmentCandidate candidate(final String deliveryId, final ShipmentId shipmentId,
                                                 final boolean inDestinationDepartment,
                                                 final boolean awaitingCourier) {
        final DeliveryId id = new DeliveryId(deliveryId);
        return new AssignmentCandidate(id, shipmentId, 1L, inDestinationDepartment, awaitingCourier,
                new DeliveryAssignmentCursor(ARRIVED_AT, id));
    }
}
