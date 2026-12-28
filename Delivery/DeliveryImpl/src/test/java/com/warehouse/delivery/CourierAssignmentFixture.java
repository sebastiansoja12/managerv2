package com.warehouse.delivery;

import com.warehouse.commonassets.identificator.DepartmentAssignmentRunId;
import com.warehouse.commonassets.identificator.DepartmentId;
import com.warehouse.commonassets.identificator.ShipmentId;
import com.warehouse.commonassets.identificator.SupplierId;
import com.warehouse.commonassets.identificator.VehicleId;
import com.warehouse.delivery.domain.enumeration.CourierAssignmentDateField;
import com.warehouse.delivery.domain.enumeration.AssignmentWindowType;
import com.warehouse.delivery.domain.enumeration.DepartmentAssignmentRunStatus;
import com.warehouse.delivery.domain.enumeration.DeliveryMethod;
import com.warehouse.delivery.domain.enumeration.PickupMethod;
import com.warehouse.delivery.domain.model.DepartmentAssignmentRun;
import com.warehouse.delivery.domain.model.Delivery;
import com.warehouse.delivery.domain.vo.Courier;
import com.warehouse.delivery.domain.vo.AssignmentRunSummary;
import com.warehouse.delivery.domain.vo.AssignmentWindow;
import com.warehouse.delivery.domain.vo.DepartmentAssignmentConfig;
import com.warehouse.delivery.domain.vo.DeliveryCarrier;
import com.warehouse.delivery.domain.vo.DeliveryStepContext;
import com.warehouse.delivery.domain.vo.DeliveryTarget;

import static com.warehouse.delivery.domain.model.DeliveryFixture.*;

import java.time.Duration;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.Set;


public final class CourierAssignmentFixture {

    public static final ZoneId WARSAW = ZoneId.of("Europe/Warsaw");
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

    public static Delivery awaitingCourierAtDestination(final ShipmentId shipmentId) {
        return acceptedIn(shipmentId, DESTINATION);
    }

    public static Delivery inTransit(final ShipmentId shipmentId) {
        return acceptedIn(shipmentId, ORIGIN);
    }

    public static Delivery assignedTo(final ShipmentId shipmentId, final SupplierId supplierId) {
        final Delivery delivery = awaitingCourierAtDestination(shipmentId);
        delivery.assignCourier(new DeliveryCarrier(supplierId, null));
        return delivery;
    }

    public static DepartmentAssignmentConfig config(final AssignmentWindowType windowType, final LocalTime start,
                                                    final LocalTime end) {
        return new DepartmentAssignmentConfig(DESTINATION, true,
                CourierAssignmentDateField.DESTINATION_ARRIVAL, windowType, start, end, WARSAW, Duration.ofMinutes(5),
                Duration.ofMinutes(15), Duration.ofHours(24), Duration.ofDays(3), 2);
    }

    public static DepartmentAssignmentRun processingRun() {
        return new DepartmentAssignmentRun(RUN_ID, 3L, DESTINATION,
                CourierAssignmentDateField.DESTINATION_ARRIVAL, new AssignmentWindow(
                Instant.parse("2026-11-24T07:00:00Z"), Instant.parse("2026-11-24T11:00:00Z"),
                Instant.parse("2026-11-21T13:00:00Z")), 2, DepartmentAssignmentRunStatus.PROCESSING, null, null,
                null, 0, "worker-1", Instant.parse("2026-11-24T13:05:00Z"), AssignmentRunSummary.empty(), null,
                TASK_CREATED_AT, TASK_CREATED_AT);
    }

    private static Delivery acceptedIn(final ShipmentId shipmentId, final DepartmentId departmentId) {
        final Delivery delivery = delivery(DeliveryTarget.shipment(shipmentId), PickupMethod.DEPARTMENT,
                DeliveryMethod.COURIER, false);
        delivery.notifyAcceptedAtDepartment(departmentId, new DeliveryStepContext(USER_ID, null, ARRIVED_AT));
        return delivery;
    }
}
