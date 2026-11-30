package com.warehouse.logisticsdelivery.domain;

import com.warehouse.commonassets.enumeration.DeliveryStatus;
import com.warehouse.commonassets.identificator.DepartmentId;
import com.warehouse.commonassets.identificator.ShipmentId;
import com.warehouse.commonassets.identificator.SignatureId;
import com.warehouse.commonassets.identificator.SupplierId;
import com.warehouse.commonassets.identificator.VehicleId;
import com.warehouse.logisticsdelivery.domain.enumeration.DeliveryCommentCode;
import com.warehouse.logisticsdelivery.domain.enumeration.DeliveryDerivationType;
import com.warehouse.logisticsdelivery.domain.enumeration.DeliveryLifecycleStatus;
import com.warehouse.logisticsdelivery.domain.enumeration.DeliveryMethod;
import com.warehouse.logisticsdelivery.domain.enumeration.DeliveryStepOutcome;
import com.warehouse.logisticsdelivery.domain.enumeration.DeliveryType;
import com.warehouse.logisticsdelivery.domain.enumeration.PickupMethod;
import com.warehouse.logisticsdelivery.domain.exception.DeliveryModificationException;
import com.warehouse.logisticsdelivery.domain.exception.DeliveryStepNotFoundException;
import com.warehouse.logisticsdelivery.domain.model.Delivery;
import com.warehouse.logisticsdelivery.domain.vo.DeliverySnapshot;
import com.warehouse.logisticsdelivery.domain.vo.DeliveryStepSnapshot;
import com.warehouse.logisticsdelivery.domain.vo.DeliveryTarget;
import org.junit.jupiter.api.Test;


import static com.warehouse.logisticsdelivery.DeliveryFixture.DELIVERY_PICKUP_POINT_ID;
import static com.warehouse.logisticsdelivery.DeliveryFixture.DESTINATION_DEPARTMENT_ID;
import static com.warehouse.logisticsdelivery.DeliveryFixture.ORIGIN_DEPARTMENT_ID;
import static com.warehouse.logisticsdelivery.DeliveryFixture.PICKUP_POINT_ID;
import static com.warehouse.logisticsdelivery.DeliveryFixture.USER_ID;
import static com.warehouse.logisticsdelivery.DeliveryFixture.courierShipmentDelivery;
import static com.warehouse.logisticsdelivery.DeliveryFixture.shipmentDelivery;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class DeliveryTest {


    @Test
    void shouldAssignResolvedDestinationToCourierDelivery() {
        final Delivery delivery = courierShipmentDelivery(new ShipmentId(10L));

        delivery.assignDestinationDepartment(DESTINATION_DEPARTMENT_ID);

        assertThat(delivery.getDestinationDepartmentId()).isEqualTo(DESTINATION_DEPARTMENT_ID);
        assertThat(delivery.getStatus()).isEqualTo(DeliveryLifecycleStatus.MODIFIED);
    }

    @Test
    void shouldKeepDeliveryUnchangedWhenResolvedDestinationIsTheSame() {
        final Delivery delivery = courierShipmentDelivery(new ShipmentId(10L));
        delivery.assignDestinationDepartment(DESTINATION_DEPARTMENT_ID);
        final DeliverySnapshot before = delivery.snapshot();

        delivery.assignDestinationDepartment(DESTINATION_DEPARTMENT_ID);

        assertThat(delivery.snapshot()).isEqualTo(before);
    }

    @Test
    void shouldRejectResolvedDestinationForPickupPointDelivery() {
        final Delivery delivery = shipmentDelivery(new ShipmentId(10L));

        assertThatThrownBy(() -> delivery.assignDestinationDepartment(new DepartmentId(9L)))
                .isInstanceOf(DeliveryModificationException.class);
    }

    @Test
    void shouldKeepRouteOnDeliveryAndNotOnCreatedStep() {
        final DeliverySnapshot delivery = shipmentDelivery(new ShipmentId(10L)).snapshot();

        assertThat(delivery.originDepartmentId()).isEqualTo(ORIGIN_DEPARTMENT_ID);
        assertThat(delivery.destinationDepartmentId()).isEqualTo(DESTINATION_DEPARTMENT_ID);
        assertThat(delivery.pickupMethod()).isEqualTo(PickupMethod.PICKUP_POINT);
        assertThat(delivery.method()).isEqualTo(DeliveryMethod.LOCKER);
        assertThat(delivery.pickupPointId()).isEqualTo(PICKUP_POINT_ID);
        assertThat(delivery.deliveryPickupPointId()).isEqualTo(DELIVERY_PICKUP_POINT_ID);
        assertThat(delivery.deliverySteps()).hasSize(1);
        assertThat(delivery.deliverySteps().get(0).departmentId()).isNull();
    }

    @Test
    void shouldChangeDestinationOfCourierDelivery() {
        final Delivery delivery = courierShipmentDelivery(new ShipmentId(10L));

        delivery.changeDestinationDepartment(new DepartmentId(8L));

        assertThat(delivery.getDestinationDepartmentId()).isEqualTo(new DepartmentId(8L));
        assertThat(delivery.getStatus()).isEqualTo(DeliveryLifecycleStatus.MODIFIED);
    }

    @Test
    void shouldKeepDestinationWhenNoneIsGiven() {
        final Delivery delivery = courierShipmentDelivery(new ShipmentId(10L));
        delivery.assignDestinationDepartment(DESTINATION_DEPARTMENT_ID);

        delivery.changeDestinationDepartment(null);

        assertThat(delivery.getDestinationDepartmentId()).isEqualTo(DESTINATION_DEPARTMENT_ID);
    }

    @Test
    void shouldIgnoreDestinationChangeOfPickupPointDelivery() {
        final Delivery delivery = shipmentDelivery(new ShipmentId(10L));

        delivery.changeDestinationDepartment(new DepartmentId(8L));

        assertThat(delivery.getDestinationDepartmentId()).isEqualTo(DESTINATION_DEPARTMENT_ID);
        assertThat(delivery.getStatus()).isEqualTo(DeliveryLifecycleStatus.CREATED);
    }

    @Test
    void shouldRejectDestinationChangeOfCompletedCourierDelivery() {
        final Delivery delivery = courierShipmentDelivery(new ShipmentId(10L));
        delivery.complete(null, USER_ID, null);

        assertThatThrownBy(() -> delivery.changeDestinationDepartment(new DepartmentId(8L)))
                .isInstanceOf(DeliveryModificationException.class);
    }

    @Test
    void shouldThrowExceptionWhenCompletingCompletedDeliveryAgain() {
        final Delivery delivery = shipmentDelivery(new ShipmentId(10L));
        delivery.complete(null, USER_ID, null);

        assertThatThrownBy(() -> delivery.complete(null, USER_ID, null))
                .isInstanceOf(DeliveryModificationException.class);
        assertThat(delivery.getDeliverySteps()).hasSize(2);
    }

    @Test
    void shouldRecordAttemptAsNextStep() {
        final Delivery delivery = shipmentDelivery(new ShipmentId(10L));

        delivery.recordAttempt(DeliveryStatus.REJECTED, USER_ID, new SupplierId(4L), new DepartmentId(7L), null,
                "Recipient absent", null);

        final DeliveryStepSnapshot attempt = delivery.snapshot().deliverySteps().get(1);
        assertThat(attempt.stepNumber()).isEqualTo(2);
        assertThat(attempt.outcome()).isEqualTo(DeliveryStepOutcome.FAILED);
        assertThat(attempt.departmentId()).isEqualTo(new DepartmentId(7L));
        assertThat(attempt.failureReason()).isEqualTo("Recipient absent");
    }

    @Test
    void shouldStartInOriginDepartment() {
        final Delivery delivery = shipmentDelivery(new ShipmentId(10L));

        assertThat(delivery.getCurrentDepartmentId()).isEqualTo(ORIGIN_DEPARTMENT_ID);
        assertThat(delivery.snapshot().currentDepartmentId()).isEqualTo(ORIGIN_DEPARTMENT_ID);
    }

    @Test
    void shouldMoveToDepartmentOfRecordedAttempt() {
        final Delivery delivery = shipmentDelivery(new ShipmentId(10L));

        delivery.recordAttempt(DeliveryStatus.REJECTED, USER_ID, null, new DepartmentId(7L), null, null, null);

        assertThat(delivery.getCurrentDepartmentId()).isEqualTo(new DepartmentId(7L));
    }

    @Test
    void shouldKeepCurrentDepartmentWhenAttemptHasNoDepartment() {
        final Delivery delivery = shipmentDelivery(new ShipmentId(10L));
        delivery.recordAttempt(DeliveryStatus.REJECTED, USER_ID, null, new DepartmentId(7L), null, null, null);

        delivery.recordAttempt(DeliveryStatus.DELIVERY, USER_ID, null, null, null, null, null);

        assertThat(delivery.getCurrentDepartmentId()).isEqualTo(new DepartmentId(7L));
    }

    @Test
    void shouldCompleteDeliveryWithFinalStep() {
        final Delivery delivery = shipmentDelivery(new ShipmentId(10L));

        delivery.complete(new SupplierId(4L), USER_ID, new DepartmentId(7L));

        final DeliverySnapshot snapshot = delivery.snapshot();
        assertThat(snapshot.status()).isEqualTo(DeliveryLifecycleStatus.COMPLETED);
        assertThat(snapshot.deliveryStatus()).isEqualTo(DeliveryStatus.DELIVERED);
        assertThat(snapshot.deliveredAt()).isNotNull();
        assertThat(snapshot.deliverySteps()).hasSize(2);
        assertThat(snapshot.deliverySteps().get(1).outcome()).isEqualTo(DeliveryStepOutcome.SUCCEEDED);
    }

    @Test
    void shouldCopyRouteForRedirectedDelivery() {
        final Delivery source = shipmentDelivery(new ShipmentId(10L));

        final DeliverySnapshot derived = Delivery.derivedFrom(source, new ShipmentId(11L),
                DeliveryDerivationType.REDIRECT, null, false, USER_ID).snapshot();

        assertThat(derived.target()).isEqualTo(DeliveryTarget.shipment(new ShipmentId(11L)));
        assertThat(derived.originDepartmentId()).isEqualTo(ORIGIN_DEPARTMENT_ID);
        assertThat(derived.destinationDepartmentId()).isEqualTo(DESTINATION_DEPARTMENT_ID);
        assertThat(derived.pickupMethod()).isEqualTo(PickupMethod.PICKUP_POINT);
        assertThat(derived.method()).isEqualTo(DeliveryMethod.LOCKER);
        assertThat(derived.pickupPointId()).isEqualTo(PICKUP_POINT_ID);
        assertThat(derived.deliveryPickupPointId()).isEqualTo(DELIVERY_PICKUP_POINT_ID);
    }

    @Test
    void shouldUseDestinationEstablishedByShipmentForDerivedDelivery() {
        final Delivery source = shipmentDelivery(new ShipmentId(10L));

        final DeliverySnapshot returned = Delivery.derivedFrom(source, new ShipmentId(11L),
                DeliveryDerivationType.RETURN, new DepartmentId(77L), false, USER_ID).snapshot();
        final DeliverySnapshot split = Delivery.derivedFrom(source, new ShipmentId(12L),
                DeliveryDerivationType.SPLIT, new DepartmentId(78L), false, USER_ID).snapshot();

        assertThat(returned.originDepartmentId()).isEqualTo(DESTINATION_DEPARTMENT_ID);
        assertThat(returned.destinationDepartmentId()).isEqualTo(new DepartmentId(77L));
        assertThat(split.originDepartmentId()).isEqualTo(ORIGIN_DEPARTMENT_ID);
        assertThat(split.destinationDepartmentId()).isEqualTo(new DepartmentId(78L));
    }

    @Test
    void shouldReverseRouteForReturnedDelivery() {
        final Delivery source = shipmentDelivery(new ShipmentId(10L));

        final DeliverySnapshot derived = Delivery.derivedFrom(source, new ShipmentId(11L),
                DeliveryDerivationType.RETURN, null, false, USER_ID).snapshot();

        assertThat(derived.originDepartmentId()).isEqualTo(DESTINATION_DEPARTMENT_ID);
        assertThat(derived.destinationDepartmentId()).isEqualTo(ORIGIN_DEPARTMENT_ID);
        assertThat(derived.pickupMethod()).isEqualTo(PickupMethod.DEPARTMENT);
        assertThat(derived.method()).isEqualTo(DeliveryMethod.COURIER);
        assertThat(derived.pickupPointId()).isNull();
        assertThat(derived.deliveryPickupPointId()).isNull();
    }

    @Test
    void shouldNotReplaceInactiveDeliveryByPalletDelivery() {
        final Delivery replaced = shipmentDelivery(new ShipmentId(10L));
        final Delivery palletDelivery = Delivery.forPallet(DeliveryTarget.pallet("p"), null, null, USER_ID);
        replaced.replaceByPalletDelivery(palletDelivery.getDeliveryId(), USER_ID);

        assertThat(replaced.isActive()).isFalse();
        assertThat(replaced.getReplacedByDeliveryId()).isEqualTo(palletDelivery.getDeliveryId());
        final DeliveryStepSnapshot replacementStep = replaced.snapshot().deliverySteps().getLast();
        assertThat(replacementStep.commentCode()).isEqualTo(DeliveryCommentCode.REPLACED_BY_PALLET_DELIVERY);
        assertThat(replacementStep.comment()).isNull();
        replaced.replaceByPalletDelivery(replaced.getDeliveryId(), USER_ID);
        assertThat(replaced.getReplacedByDeliveryId()).isEqualTo(palletDelivery.getDeliveryId());
    }

    @Test
    void shouldKeepOriginalOriginAndRecordUnloadDepartmentAfterPalletUnloading() {
        final DepartmentId unloadDepartmentId = new DepartmentId(8L);
        final Delivery replaced = shipmentDelivery(new ShipmentId(10L));
        replaced.replaceByPalletDelivery(
                Delivery.forPallet(DeliveryTarget.pallet("p"), null, null, USER_ID).getDeliveryId(), USER_ID);

        final Delivery continuation = Delivery.continuedAfterPalletUnloading(replaced, unloadDepartmentId, USER_ID);

        final DeliverySnapshot snapshot = continuation.snapshot();
        assertThat(snapshot.deliveryId()).isNotEqualTo(replaced.getDeliveryId());
        assertThat(snapshot.target()).isEqualTo(replaced.getTarget());
        assertThat(snapshot.status()).isEqualTo(DeliveryLifecycleStatus.CREATED);
        assertThat(snapshot.originDepartmentId()).isEqualTo(ORIGIN_DEPARTMENT_ID);
        assertThat(snapshot.destinationDepartmentId()).isEqualTo(DESTINATION_DEPARTMENT_ID);
        assertThat(snapshot.method()).isEqualTo(DeliveryMethod.LOCKER);
        assertThat(snapshot.deliveryPickupPointId()).isEqualTo(DELIVERY_PICKUP_POINT_ID);
        assertThat(continuation.getReplacedByDeliveryId()).isNull();
        final DeliveryStepSnapshot continuationStep = snapshot.deliverySteps().getLast();
        assertThat(continuationStep.commentCode()).isEqualTo(DeliveryCommentCode.UNLOADED_FROM_PALLET);
        assertThat(continuationStep.departmentId()).isEqualTo(unloadDepartmentId);
        assertThat(snapshot.currentDepartmentId()).isEqualTo(unloadDepartmentId);
    }

    @Test
    void shouldUseUnloadDepartmentAsOriginWhenReplacedDeliveryHasNoOrigin() {
        final DepartmentId unloadDepartmentId = new DepartmentId(8L);
        final Delivery replaced = new Delivery(DeliveryTarget.shipment(new ShipmentId(10L)), new ShipmentId(10L),
                DeliveryType.OUTBOUND, null, DESTINATION_DEPARTMENT_ID, PickupMethod.DEPARTMENT,
                DeliveryMethod.COURIER, null, null, null, false, USER_ID);
        replaced.replaceByPalletDelivery(
                Delivery.forPallet(DeliveryTarget.pallet("p"), null, null, USER_ID).getDeliveryId(), USER_ID);

        final Delivery continuation = Delivery.continuedAfterPalletUnloading(replaced, unloadDepartmentId, USER_ID);

        assertThat(continuation.getOriginDepartmentId()).isEqualTo(unloadDepartmentId);
        assertThat(continuation.getDestinationDepartmentId()).isEqualTo(DESTINATION_DEPARTMENT_ID);
    }

    @Test
    void shouldContinueReplacedDeliveryFromOriginalOriginWhenPalletLoadingIsReverted() {
        final Delivery replaced = shipmentDelivery(new ShipmentId(10L));
        replaced.replaceByPalletDelivery(
                Delivery.forPallet(DeliveryTarget.pallet("p"), null, null, USER_ID).getDeliveryId(), USER_ID);

        final DeliverySnapshot snapshot = Delivery.continuedAfterPalletLoadingReverted(replaced, USER_ID).snapshot();

        assertThat(snapshot.originDepartmentId()).isEqualTo(ORIGIN_DEPARTMENT_ID);
        assertThat(snapshot.deliverySteps().getLast().commentCode())
                .isEqualTo(DeliveryCommentCode.PALLET_LOADING_REVERTED);
    }

    @Test
    void shouldThrowExceptionWhenContinuingDeliveryNotReplacedByPallet() {
        final Delivery canceled = shipmentDelivery(new ShipmentId(10L));
        canceled.markAsCanceled();

        assertThatThrownBy(() -> Delivery.continuedAfterPalletUnloading(canceled, ORIGIN_DEPARTMENT_ID, USER_ID))
                .isInstanceOf(DeliveryModificationException.class);
    }

    @Test
    void shouldAssignSupplierAndVehicleToActiveDelivery() {
        final Delivery delivery = shipmentDelivery(new ShipmentId(10L));

        delivery.assignSupplier(new SupplierId(4L), new VehicleId(9L));

        assertThat(delivery.getSupplierId()).isEqualTo(new SupplierId(4L));
        assertThat(delivery.getVehicleId()).isEqualTo(new VehicleId(9L));
        assertThat(delivery.getStatus()).isEqualTo(DeliveryLifecycleStatus.MODIFIED);
    }

    @Test
    void shouldChangeConditionsOfDelivery() {
        final Delivery delivery = shipmentDelivery(new ShipmentId(10L));

        delivery.changeConditions(DeliveryMethod.COURIER, true, "Call before", null);

        final DeliverySnapshot snapshot = delivery.snapshot();
        assertThat(snapshot.method()).isEqualTo(DeliveryMethod.COURIER);
        assertThat(snapshot.signatureRequired()).isTrue();
        assertThat(snapshot.instructions()).isEqualTo("Call before");
    }

    @Test
    void shouldCommentStepOfCompletedDeliveryWithoutChangingLifecycle() {
        final Delivery delivery = shipmentDelivery(new ShipmentId(10L));
        delivery.complete(null, USER_ID, null);

        delivery.commentStep(2, "Left at reception");

        assertThat(delivery.snapshot().deliverySteps().get(1).comment()).isEqualTo("Left at reception");
        assertThat(delivery.getStatus()).isEqualTo(DeliveryLifecycleStatus.COMPLETED);
    }

    @Test
    void shouldCorrectStepStatusAndRecomputeOutcome() {
        final Delivery delivery = shipmentDelivery(new ShipmentId(10L));
        delivery.recordAttempt(DeliveryStatus.REJECTED, USER_ID, null, null, null, "Recipient absent", null);

        delivery.correctStepStatus(2, DeliveryStatus.DELIVERED);

        final DeliveryStepSnapshot step = delivery.snapshot().deliverySteps().get(1);
        assertThat(step.outcome()).isEqualTo(DeliveryStepOutcome.SUCCEEDED);
        assertThat(step.failureReason()).isNull();
    }

    @Test
    void shouldAttachSignatureOnlyToSucceededStep() {
        final Delivery delivery = shipmentDelivery(new ShipmentId(10L));
        delivery.recordAttempt(DeliveryStatus.REJECTED, USER_ID, null, null, null, null, null);
        delivery.recordAttempt(DeliveryStatus.DELIVERED, USER_ID, null, null, null, null, null);

        assertThatThrownBy(() -> delivery.attachStepSignature(2, new SignatureId(11L)))
                .isInstanceOf(DeliveryModificationException.class);
        delivery.attachStepSignature(3, new SignatureId(11L));
        assertThat(delivery.snapshot().deliverySteps().get(2).signatureId()).isEqualTo(new SignatureId(11L));
    }

    @Test
    void shouldReassignCarrierOfStep() {
        final Delivery delivery = shipmentDelivery(new ShipmentId(10L));
        delivery.recordAttempt(DeliveryStatus.DELIVERY, USER_ID, null, null, null, null, null);

        delivery.reassignStepCarrier(2, new SupplierId(4L), new VehicleId(9L));

        final DeliveryStepSnapshot step = delivery.snapshot().deliverySteps().get(1);
        assertThat(step.supplierId()).isEqualTo(new SupplierId(4L));
        assertThat(step.vehicleId()).isEqualTo(new VehicleId(9L));
    }

    @Test
    void shouldThrowExceptionWhenStepDoesNotExist() {
        final Delivery delivery = shipmentDelivery(new ShipmentId(10L));

        assertThatThrownBy(() -> delivery.commentStep(5, "comment"))
                .isInstanceOf(DeliveryStepNotFoundException.class);
    }

    @Test
    void shouldThrowExceptionWhenCorrectingStepOfCompletedDelivery() {
        final Delivery delivery = shipmentDelivery(new ShipmentId(10L));
        delivery.complete(null, USER_ID, null);

        assertThatThrownBy(() -> delivery.correctStepStatus(2, DeliveryStatus.REJECTED))
                .isInstanceOf(DeliveryModificationException.class);
    }
}
