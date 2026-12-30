package com.warehouse.delivery.domain.model;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.UUID;

import com.warehouse.commonassets.enumeration.delivery.DeliveryAttemptResult;
import com.warehouse.commonassets.enumeration.delivery.DeliveryCancelReason;
import com.warehouse.commonassets.identificator.DeliveryStepId;
import com.warehouse.commonassets.identificator.DepartmentId;
import com.warehouse.commonassets.identificator.PalletId;
import com.warehouse.commonassets.identificator.PickupPointId;
import com.warehouse.commonassets.identificator.ShipmentId;
import com.warehouse.commonassets.identificator.SupplierId;
import com.warehouse.commonassets.identificator.UserId;
import com.warehouse.commonassets.identificator.VehicleId;
import com.warehouse.commonassets.enumeration.delivery.DeliveryMethod;
import com.warehouse.commonassets.enumeration.delivery.PickupMethod;
import com.warehouse.delivery.domain.vo.DeliveryCarrier;
import com.warehouse.delivery.domain.vo.DeliveryConditions;
import com.warehouse.delivery.domain.vo.DeliveryDestination;
import com.warehouse.delivery.domain.vo.DeliveryOrigin;
import com.warehouse.delivery.domain.vo.DeliveryStepContext;
import com.warehouse.delivery.domain.vo.DeliveryTarget;

public final class DeliveryFixture {

    public static final LocalDateTime CREATED_AT = LocalDateTime.of(2026, 12, 28, 8, 0);
    public static final Instant REQUESTED_AT = Instant.parse("2026-12-28T08:00:00Z");
    public static final Instant STEP_REQUESTED_AT = REQUESTED_AT.plusMillis(1);
    public static final LocalDateTime OCCURRED_AT = CREATED_AT.plusHours(2);
    public static final LocalDateTime ARRIVED_AT = LocalDateTime.of(2026, 11, 24, 9, 15);
    public static final DepartmentId ORIGIN = new DepartmentId(1L);
    public static final DepartmentId DESTINATION = new DepartmentId(2L);
    public static final PickupPointId PICKUP_POINT = new PickupPointId(UUID.randomUUID());
    public static final UserId USER_ID = new UserId(5L);
    public static final DeliveryCarrier COURIER = new DeliveryCarrier(new SupplierId(11L), new VehicleId(21L));
    public static final DeliveryCarrier OTHER_COURIER = new DeliveryCarrier(new SupplierId(12L), new VehicleId(22L));
    public static final DeliveryStepContext BY_COURIER = new DeliveryStepContext(USER_ID, COURIER, OCCURRED_AT);
    public static final DeliveryStepContext BY_DEPARTMENT = new DeliveryStepContext(USER_ID, null, OCCURRED_AT);
    public static final DeliveryTarget SHIPMENT = DeliveryTarget.shipment(new ShipmentId(10L));
    public static final DeliveryTarget PALLET = DeliveryTarget.pallet(new PalletId("PAL-1"));

    private static final DeliveryFactory FACTORY =
            new DeliveryFactory(Clock.fixed(Instant.parse("2026-12-28T08:00:00Z"), ZoneOffset.UTC));

    private DeliveryFixture() {
    }

    public static Delivery shipmentDelivery() {
        return delivery(SHIPMENT, PickupMethod.COURIER, DeliveryMethod.COURIER, false);
    }

    public static Delivery signedDelivery() {
        return delivery(SHIPMENT, PickupMethod.COURIER, DeliveryMethod.COURIER, true);
    }

    public static Delivery palletDelivery() {
        return delivery(PALLET, null, DeliveryMethod.DEPARTMENT, false);
    }

    public static Delivery delivery(final DeliveryTarget target, final PickupMethod pickupMethod,
                                    final DeliveryMethod method, final boolean signatureRequired) {
        return FACTORY.create(command(target, pickupMethod, method, signatureRequired));
    }

    public static Delivery awaitingCourierAtDestination(final ShipmentId shipmentId) {
        final Delivery delivery = delivery(DeliveryTarget.shipment(shipmentId), PickupMethod.DEPARTMENT,
                DeliveryMethod.COURIER, false);
        delivery.notifyAcceptedAtDepartment(DESTINATION, new DeliveryStepContext(USER_ID, null, ARRIVED_AT),
                STEP_REQUESTED_AT);
        return delivery;
    }

    public static Delivery assignedTo(final ShipmentId shipmentId, final SupplierId supplierId) {
        final Delivery delivery = awaitingCourierAtDestination(shipmentId);
        delivery.assignCourier(new DeliveryCarrier(supplierId, null));
        return delivery;
    }

    public static CreateDeliveryCommand command(final DeliveryTarget target, final PickupMethod pickupMethod,
                                                final DeliveryMethod method, final boolean signatureRequired) {
        return command(target, pickupMethod, method, signatureRequired, REQUESTED_AT);
    }

    public static CreateDeliveryCommand command(final DeliveryTarget target, final PickupMethod pickupMethod,
                                                final DeliveryMethod method, final boolean signatureRequired,
                                                final Instant requestedAt) {
        final boolean sentFromPoint = pickupMethod == PickupMethod.PICKUP_POINT || pickupMethod == PickupMethod.LOCKER;
        final boolean deliveredToPoint = method == DeliveryMethod.PICKUP_POINT || method == DeliveryMethod.LOCKER;
        return new CreateDeliveryCommand(target,
                new DeliveryOrigin(ORIGIN, pickupMethod, sentFromPoint ? PICKUP_POINT : null),
                new DeliveryDestination(DESTINATION, method, deliveredToPoint ? PICKUP_POINT : null),
                null, new DeliveryConditions(signatureRequired, null, null), USER_ID, requestedAt);
    }

    public static DeliveryStepId stepId(final Delivery delivery, final int stepNumber) {
        return delivery.snapshot().steps().get(stepNumber - 1).id();
    }

    public static Delivery failedDelivery() {
        final Delivery delivery = shipmentDelivery();
        delivery.notifyAttemptFailed(DeliveryAttemptResult.RECIPIENT_UNAVAILABLE, null, BY_COURIER);
        return delivery;
    }

    public static Delivery closedDelivery() {
        final Delivery delivery = failedDelivery();
        delivery.notifyDelivered(null, null, BY_COURIER, STEP_REQUESTED_AT);
        return delivery;
    }

    public static Delivery canceledDelivery() {
        final Delivery delivery = failedDelivery();
        delivery.notifyCanceled(DeliveryCancelReason.REROUTED, STEP_REQUESTED_AT);
        return delivery;
    }
}
