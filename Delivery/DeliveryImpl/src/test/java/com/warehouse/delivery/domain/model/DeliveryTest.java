package com.warehouse.delivery.domain.model;

import com.warehouse.delivery.domain.vo.DeliveryRequestTimes;
import static com.warehouse.delivery.domain.model.DeliveryFixture.*;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.Clock;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import java.util.stream.Stream;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.MethodSource;

import com.warehouse.commonassets.enumeration.delivery.DeliveryAttemptResult;
import com.warehouse.commonassets.enumeration.delivery.DeliveryCancelReason;
import com.warehouse.commonassets.enumeration.delivery.DeliveryDerivationType;
import com.warehouse.commonassets.enumeration.delivery.DeliveryLocationType;
import com.warehouse.commonassets.enumeration.delivery.DeliveryStatus;
import com.warehouse.commonassets.enumeration.delivery.DeliveryStepStatus;
import com.warehouse.commonassets.identificator.DeliveryStepId;
import com.warehouse.commonassets.identificator.DepartmentId;
import com.warehouse.commonassets.identificator.ShipmentId;
import com.warehouse.commonassets.identificator.SignatureId;
import com.warehouse.commonassets.enumeration.delivery.DeliveryMethod;
import com.warehouse.commonassets.enumeration.delivery.PickupMethod;
import com.warehouse.delivery.domain.exception.DeliveryModificationException;
import com.warehouse.delivery.domain.exception.DeliveryStepNotFoundException;
import com.warehouse.delivery.domain.vo.DeliveryConditions;
import com.warehouse.delivery.domain.vo.DeliveryDestination;
import com.warehouse.delivery.domain.vo.DeliveryOrigin;
import com.warehouse.delivery.domain.vo.DeliverySnapshot;
import com.warehouse.delivery.domain.vo.DeliveryState;
import com.warehouse.delivery.domain.vo.DeliveryStepContext;
import com.warehouse.delivery.domain.vo.DeliveryStepSnapshot;

class DeliveryTest {

    @ParameterizedTest
    @CsvSource(value = {"COURIER,SENDER", "PICKUP_POINT,PICKUP_POINT", "LOCKER,LOCKER", "DEPARTMENT,DEPARTMENT",
            "NULL,DEPARTMENT"}, nullValues = "NULL")
    void shouldStartAtPlaceResolvedFromPickupMethod(final PickupMethod pickupMethod,
                                                    final DeliveryLocationType locationType) {
        final DeliverySnapshot delivery = delivery(SHIPMENT, pickupMethod, DeliveryMethod.COURIER, false).snapshot();

        assertThat(delivery.status()).isEqualTo(DeliveryStatus.CREATED);
        assertThat(delivery.currentDepartmentId()).isEqualTo(ORIGIN);
        assertThat(delivery.acceptedAt()).isNull();
        assertThat(delivery.createdAt()).isEqualTo(CREATED_AT);
        assertThat(delivery.steps()).hasSize(1).allSatisfy(step -> {
            assertThat(step.stepNumber()).isEqualTo(1);
            assertThat(step.status()).isEqualTo(DeliveryStepStatus.CREATED);
            assertThat(step.location().type()).isEqualTo(locationType);
        });
    }

    @Test
    void shouldReplaceCancelReasonOnlyOfConsolidatedDelivery() {
        final Delivery consolidated = shipmentDelivery();
        consolidated.notifyCanceled(DeliveryCancelReason.CONSOLIDATED, at(1));
        final Delivery canceled = canceledDelivery();

        consolidated.notifyCanceled(DeliveryCancelReason.SHIPMENT_WITHDRAWN, at(2));
        canceled.notifyCanceled(DeliveryCancelReason.CONSOLIDATED, at(3));

        assertThat(consolidated.snapshot().cancelReason()).isEqualTo(DeliveryCancelReason.SHIPMENT_WITHDRAWN);
        assertThat(consolidated.isConsolidated()).isFalse();
        assertThat(canceled.snapshot().cancelReason()).isEqualTo(DeliveryCancelReason.REROUTED);
    }

    @Test
    void shouldResumeDeliveryInLastKnownDepartment() {
        final Delivery accepted = shipmentDelivery();
        accepted.notifyAcceptedAtDepartment(DESTINATION, BY_DEPARTMENT, at(1));
        final DeliveryFactory factory = new DeliveryFactory(Clock.systemUTC());

        assertThat(factory.createResumed(accepted, null, USER_ID, REQUESTED_AT)
                .isAwaitingCourierAtDestination()).isTrue();
        assertThat(factory.createResumed(shipmentDelivery(), null, USER_ID, REQUESTED_AT).snapshot().steps())
                .hasSize(1);
    }

    @Test
    void shouldCloseDeliveryWithDeliveredStep() {
        final Delivery delivery = shipmentDelivery();
        delivery.notifyCollected(BY_COURIER, at(1));
        delivery.notifyAcceptedAtDepartment(DESTINATION, BY_DEPARTMENT, at(2));
        delivery.notifySentOut(BY_COURIER, at(3));
        delivery.notifyAttemptFailed(DeliveryAttemptResult.RECIPIENT_UNAVAILABLE, null, BY_COURIER);
        delivery.notifyAcceptedAtDepartment(DESTINATION, BY_DEPARTMENT, at(4));
        delivery.notifySentOut(BY_COURIER, at(5));
        assertThat(delivery.snapshot().status()).isEqualTo(DeliveryStatus.IN_PROGRESS);

        delivery.notifyDelivered(null, null, BY_COURIER, at(6));

        assertThat(delivery.snapshot().status()).isEqualTo(DeliveryStatus.CLOSED);
        assertThat(delivery.snapshot().closedAt()).isEqualTo(OCCURRED_AT);
        assertThat(delivery.snapshot().steps()).extracting(DeliveryStepSnapshot::status).containsExactly(
                DeliveryStepStatus.CREATED, DeliveryStepStatus.COLLECTED, DeliveryStepStatus.ACCEPTED,
                DeliveryStepStatus.OUT_FOR_DELIVERY, DeliveryStepStatus.ATTEMPT_FAILED, DeliveryStepStatus.ACCEPTED,
                DeliveryStepStatus.OUT_FOR_DELIVERY, DeliveryStepStatus.DELIVERED);
        assertThat(delivery.snapshot().steps()).extracting(DeliveryStepSnapshot::stepNumber)
                .containsExactly(1, 2, 3, 4, 5, 6, 7, 8);
    }

    @Test
    void shouldDeliverDirectlyFromCreated() {
        final Delivery delivery = shipmentDelivery();

        delivery.notifyDelivered(null, null, BY_COURIER, at(1));

        assertThat(delivery.snapshot().status()).isEqualTo(DeliveryStatus.CLOSED);
        assertThat(delivery.snapshot().steps()).hasSize(2);
    }

    static Stream<Consumer<Delivery>> changesOfActiveDelivery() {
        return Stream.of(
                delivery -> delivery.notifyCollected(BY_COURIER, at(1)),
                delivery -> delivery.notifyAcceptedAtDepartment(DESTINATION, BY_DEPARTMENT, at(2)),
                delivery -> delivery.notifySentOut(BY_COURIER, at(3)),
                delivery -> delivery.notifyAttemptFailed(DeliveryAttemptResult.REJECTED, null, BY_COURIER),
                delivery -> delivery.assignCourier(OTHER_COURIER),
                delivery -> delivery.changePlan(new DeliveryOrigin(DESTINATION, null, null),
                        delivery.snapshot().destination(), delivery.snapshot().conditions()),
                delivery -> delivery.changeDestinationDepartment(new DepartmentId(9L), at(5)),
                delivery -> delivery.correctAttemptResult(stepId(delivery, 2), DeliveryAttemptResult.REJECTED),
                delivery -> delivery.reassignStepCarrier(stepId(delivery, 2), OTHER_COURIER));
    }

    @ParameterizedTest
    @MethodSource("changesOfActiveDelivery")
    void shouldRefuseChangeOfFinishedDelivery(final Consumer<Delivery> change) {
        for (final Delivery delivery : List.of(closedDelivery(), canceledDelivery())) {
            final DeliverySnapshot before = delivery.snapshot();

            assertThatThrownBy(() -> change.accept(delivery)).isInstanceOf(DeliveryModificationException.class);

            assertThat(delivery.snapshot()).isEqualTo(before);
        }
    }

    @Test
    void shouldNotDeliverFinishedDeliveryAgain() {
        final Delivery closed = closedDelivery();
        final DeliverySnapshot delivered = closed.snapshot();

        closed.notifyDelivered(null, null, BY_COURIER, at(1));

        assertThat(closed.snapshot()).isEqualTo(delivered);
        assertThatThrownBy(() -> canceledDelivery().notifyDelivered(null, null, BY_COURIER, at(1)))
                .isInstanceOf(DeliveryModificationException.class);
    }

    @Test
    void shouldKeepCreatedStatusWhenCourierIsAssigned() {
        final Delivery delivery = shipmentDelivery();

        delivery.assignCourier(COURIER);

        assertThat(delivery.snapshot().carrier()).isEqualTo(COURIER);
        assertThat(delivery.snapshot().status()).isEqualTo(DeliveryStatus.CREATED);
        assertThat(delivery.snapshot().steps()).hasSize(1);
    }

    @Test
    void shouldNotRecordCollectionTwiceForSameCourier() {
        final Delivery delivery = shipmentDelivery();
        delivery.notifyCollected(BY_COURIER, at(1));
        final DeliverySnapshot collected = delivery.snapshot();

        delivery.notifyCollected(new DeliveryStepContext(USER_ID, COURIER, OCCURRED_AT.plusHours(1)),
                at(2));

        assertThat(delivery.snapshot()).isEqualTo(collected);
        assertThat(collected.carrier()).isEqualTo(COURIER);
        assertThat(collected.steps()).hasSize(2);
    }

    @Test
    void shouldKeepAssignedCourierWhenAnotherCourierCollects() {
        final Delivery delivery = shipmentDelivery();
        delivery.assignCourier(COURIER);

        delivery.notifyCollected(new DeliveryStepContext(USER_ID, OTHER_COURIER, OCCURRED_AT), at(1));

        assertThat(delivery.snapshot().carrier()).isEqualTo(COURIER);
        assertThat(delivery.snapshot().collectedBy().supplierId()).isEqualTo(OTHER_COURIER.supplierId());
        assertThat(delivery.snapshot().steps().getLast().carrier()).isEqualTo(OTHER_COURIER);
    }

    @Test
    void shouldRefuseCollectionWithoutCourier() {
        final Delivery delivery = shipmentDelivery();

        assertThatThrownBy(() -> delivery.notifyCollected(BY_DEPARTMENT, at(1)))
                .isInstanceOf(DeliveryModificationException.class);

        assertThat(delivery.snapshot().steps()).hasSize(1);
    }

    @Test
    void shouldRecordCourierWhoBroughtShipmentAndKeepAssignedCourier() {
        final Delivery delivery = shipmentDelivery();
        delivery.assignCourier(COURIER);

        delivery.notifyAcceptedAtDepartment(ORIGIN, new DeliveryStepContext(USER_ID, OTHER_COURIER, OCCURRED_AT),
                at(1));

        assertThat(delivery.snapshot().carrier()).isEqualTo(COURIER);
        assertThat(delivery.snapshot().steps().getLast().carrier()).isEqualTo(OTHER_COURIER);
    }

    @Test
    void shouldRecordNoCourierWhenShipmentCameFromAnotherDepartment() {
        final Delivery delivery = shipmentDelivery();
        delivery.assignCourier(COURIER);

        delivery.notifyAcceptedAtDepartment(DESTINATION, BY_DEPARTMENT, at(1));

        assertThat(delivery.snapshot().carrier()).isEqualTo(COURIER);
        assertThat(delivery.snapshot().steps().getLast().carrier()).isNull();
    }

    @Test
    void shouldNotRecordAcceptanceTwiceInSameDepartment() {
        final Delivery delivery = shipmentDelivery();
        delivery.notifyAcceptedAtDepartment(ORIGIN, BY_DEPARTMENT, at(1));
        final DeliverySnapshot accepted = delivery.snapshot();

        delivery.notifyAcceptedAtDepartment(ORIGIN, new DeliveryStepContext(USER_ID, null, OCCURRED_AT.plusHours(1)),
                at(2));

        assertThat(delivery.snapshot()).isEqualTo(accepted);
        assertThat(accepted.acceptedAt()).isEqualTo(OCCURRED_AT);
    }

    @Test
    void shouldRecordAcceptanceInAnotherDepartment() {
        final Delivery delivery = shipmentDelivery();
        delivery.notifyAcceptedAtDepartment(ORIGIN, BY_DEPARTMENT, at(1));

        delivery.notifyAcceptedAtDepartment(DESTINATION,
                new DeliveryStepContext(USER_ID, null, OCCURRED_AT.plusHours(1)), at(2));

        assertThat(delivery.snapshot().currentDepartmentId()).isEqualTo(DESTINATION);
        assertThat(delivery.snapshot().acceptedAt()).isEqualTo(OCCURRED_AT.plusHours(1));
        assertThat(delivery.snapshot().steps()).hasSize(3);
    }

    @Test
    void shouldRecordRequestedFailedAttemptOnce() {
        final Delivery delivery = shipmentDelivery();
        delivery.notifyAcceptedAtDepartment(DESTINATION, BY_DEPARTMENT, at(1));
        delivery.assignCourier(COURIER);
        delivery.notifySentOut(BY_COURIER, at(2));

        delivery.notifyAttemptFailed(DeliveryAttemptResult.REJECTED, "Damaged", BY_COURIER, at(3));
        delivery.notifyAttemptFailed(DeliveryAttemptResult.REJECTED, "Damaged", BY_COURIER, at(3));

        assertThat(delivery.snapshot().steps()).extracting(DeliveryStepSnapshot::status).containsExactly(
                DeliveryStepStatus.CREATED, DeliveryStepStatus.ACCEPTED, DeliveryStepStatus.OUT_FOR_DELIVERY,
                DeliveryStepStatus.ATTEMPT_FAILED);
        assertThat(delivery.snapshot().steps().getLast().comment()).isEqualTo("Damaged");
    }

    @Test
    void shouldRecordRejectedAttemptReportedAfterReturnStarted() {
        final Delivery delivery = shipmentDelivery();
        delivery.notifyAcceptedAtDepartment(DESTINATION, BY_DEPARTMENT, at(1));
        delivery.notifyDerived(DeliveryDerivationType.RETURN);

        delivery.notifyAttemptFailed(DeliveryAttemptResult.REJECTED, null, BY_COURIER, at(2));

        assertThat(delivery.snapshot().status()).isEqualTo(DeliveryStatus.CANCELED);
        assertThat(delivery.snapshot().steps().getLast().status()).isEqualTo(DeliveryStepStatus.ATTEMPT_FAILED);
    }

    @Test
    void shouldStayInLastAcceptingDepartmentAfterLaterSteps() {
        final Delivery delivery = shipmentDelivery();
        delivery.notifyAcceptedAtDepartment(ORIGIN, BY_DEPARTMENT, at(1));
        delivery.notifyAcceptedAtDepartment(DESTINATION, BY_DEPARTMENT, at(2));
        delivery.assignCourier(COURIER);
        delivery.notifySentOut(BY_COURIER, at(3));
        delivery.notifyAttemptFailed(DeliveryAttemptResult.REJECTED, null, BY_COURIER);

        assertThat(Delivery.rehydrate(delivery.state()).snapshot().currentDepartmentId()).isEqualTo(DESTINATION);
        assertThat(Delivery.rehydrate(delivery.state()).snapshot().acceptedAt()).isEqualTo(OCCURRED_AT);
        assertThat(delivery.snapshot().steps().getLast().location().departmentId()).isEqualTo(DESTINATION);
    }

    @Test
    void shouldReleaseCollectionWhenAcceptedInDepartment() {
        final Delivery delivery = shipmentDelivery();
        delivery.notifyCollected(BY_COURIER, at(1));

        delivery.notifyAcceptedAtDepartment(DESTINATION, BY_DEPARTMENT, at(2));

        assertThat(delivery.snapshot().collectedBy().releasedAt()).isEqualTo(OCCURRED_AT);
    }

    @Test
    void shouldRefuseSendOutWithoutCourier() {
        final Delivery delivery = shipmentDelivery();

        assertThatThrownBy(() -> delivery.notifySentOut(BY_DEPARTMENT, at(1)))
                .isInstanceOf(DeliveryModificationException.class);

        assertThat(delivery.snapshot().steps()).hasSize(1);
    }

    @Test
    void shouldNotRecordSendOutTwice() {
        final Delivery delivery = shipmentDelivery();
        delivery.assignCourier(COURIER);
        delivery.notifySentOut(BY_DEPARTMENT, at(1));

        delivery.notifySentOut(BY_DEPARTMENT, at(2));

        assertThat(delivery.snapshot().steps()).hasSize(2);
        assertThat(delivery.snapshot().steps().getLast().carrier()).isEqualTo(COURIER);
    }

    @Test
    void shouldIgnoreRepeatedSendOutAfterCourierIsUnassigned() {
        final Delivery delivery = shipmentDelivery();
        delivery.assignCourier(COURIER);
        delivery.notifySentOut(BY_DEPARTMENT, at(1));
        delivery.assignCourier(null);

        delivery.notifySentOut(BY_DEPARTMENT, at(2));

        assertThat(delivery.snapshot().steps()).hasSize(2);
    }

    @Test
    void shouldDeliverPalletAtDestinationDepartment() {
        final Delivery delivery = palletDelivery();

        delivery.notifyDelivered(null, null, BY_DEPARTMENT, at(1));

        assertThat(delivery.snapshot().steps().getLast().location().type()).isEqualTo(DeliveryLocationType.DEPARTMENT);
        assertThat(delivery.snapshot().steps().getLast().location().departmentId()).isEqualTo(DESTINATION);
    }

    @ParameterizedTest
    @CsvSource({"COURIER,RECIPIENT", "PICKUP_POINT,PICKUP_POINT", "LOCKER,LOCKER", "DEPARTMENT,DEPARTMENT"})
    void shouldDeliverAtPlaceResolvedFromMethod(final DeliveryMethod method,
                                                        final DeliveryLocationType locationType) {
        final Delivery delivery = delivery(SHIPMENT, PickupMethod.COURIER, method, false);

        delivery.notifyDelivered(null, null, BY_COURIER, at(1));

        assertThat(delivery.snapshot().steps().getLast().location().type()).isEqualTo(locationType);
    }

    @Test
    void shouldAwaitCourierOnlyAfterAcceptanceInDestinationDepartment() {
        final Delivery delivery = shipmentDelivery();
        assertThat(delivery.isAwaitingCourierAtDestination()).isFalse();
        delivery.notifyAcceptedAtDepartment(ORIGIN, BY_DEPARTMENT, at(1));
        assertThat(delivery.isAwaitingCourierAtDestination()).isFalse();

        delivery.notifyAcceptedAtDepartment(DESTINATION, BY_DEPARTMENT, at(2));

        assertThat(delivery.isAwaitingCourierAtDestination()).isTrue();
        delivery.assignCourier(COURIER);
        assertThat(delivery.isAwaitingCourierAtDestination()).isFalse();
    }

    @Test
    void shouldNotAwaitCourierWhenMethodIsNotCourierOrDeliveryIsFinished() {
        final Delivery canceled = shipmentDelivery();
        final Delivery pickupPoint = delivery(SHIPMENT, PickupMethod.COURIER, DeliveryMethod.PICKUP_POINT, false);
        final Delivery pallet = palletDelivery();
        List.of(canceled, pickupPoint, pallet)
                .forEach(delivery -> delivery.notifyAcceptedAtDepartment(DESTINATION, BY_DEPARTMENT, at(1)));
        canceled.notifyCanceled(DeliveryCancelReason.MANUAL, at(2));

        assertThat(List.of(canceled, pickupPoint, pallet)).noneMatch(Delivery::isAwaitingCourierAtDestination);
    }

    @Test
    void shouldRequireCancelReason() {
        final Delivery delivery = shipmentDelivery();

        assertThatThrownBy(() -> delivery.notifyCanceled(null, at(1)))
                .isInstanceOf(DeliveryModificationException.class);

        assertThat(delivery.snapshot().status()).isEqualTo(DeliveryStatus.CREATED);
    }

    @Test
    void shouldKeepFirstCancelReason() {
        final Delivery delivery = canceledDelivery();

        delivery.notifyCanceled(DeliveryCancelReason.MANUAL, at(1));

        assertThat(delivery.snapshot().status()).isEqualTo(DeliveryStatus.CANCELED);
        assertThat(delivery.snapshot().cancelReason()).isEqualTo(DeliveryCancelReason.REROUTED);
    }

    @Test
    void shouldRefuseToCancelClosedDelivery() {
        final Delivery delivery = closedDelivery();

        assertThatThrownBy(() -> delivery.notifyCanceled(DeliveryCancelReason.MANUAL, at(1)))
                .isInstanceOf(DeliveryModificationException.class);

        assertThat(delivery.snapshot().status()).isEqualTo(DeliveryStatus.CLOSED);
    }

    @Test
    void shouldCorrectResultOfFailedAttempt() {
        final Delivery delivery = failedDelivery();

        delivery.correctAttemptResult(stepId(delivery, 2), DeliveryAttemptResult.REJECTED);

        assertThat(delivery.snapshot().steps()).hasSize(2);
        assertThat(delivery.snapshot().steps().getLast().status()).isEqualTo(DeliveryStepStatus.ATTEMPT_FAILED);
        assertThat(delivery.snapshot().steps().getLast().attemptResult()).isEqualTo(DeliveryAttemptResult.REJECTED);
    }

    @Test
    void shouldRefuseFailedAttemptWithoutResult() {
        final Delivery delivery = shipmentDelivery();
        final DeliverySnapshot before = delivery.snapshot();

        assertThatThrownBy(() -> delivery.notifyAttemptFailed(null, null, BY_COURIER))
                .isInstanceOf(DeliveryModificationException.class);

        assertThat(delivery.snapshot()).isEqualTo(before);
    }

    @Test
    void shouldRefuseToCorrectStepOtherThanFailedAttempt() {
        final Delivery delivery = shipmentDelivery();

        assertThatThrownBy(() -> delivery.correctAttemptResult(stepId(delivery, 1), DeliveryAttemptResult.REJECTED))
                .isInstanceOf(DeliveryModificationException.class);
    }

    @Test
    void shouldThrowExceptionWhenStepDoesNotExist() {
        assertThatThrownBy(() -> shipmentDelivery().changeStepComment(DeliveryStepId.generate(), "Comment"))
                .isInstanceOf(DeliveryStepNotFoundException.class);
    }

    @Test
    void shouldChangeCommentOfClosedDelivery() {
        final Delivery delivery = closedDelivery();

        delivery.changeStepComment(stepId(delivery, 3), "Left with the recipient");

        assertThat(delivery.snapshot().steps().getLast().comment()).isEqualTo("Left with the recipient");
        assertThat(delivery.snapshot().status()).isEqualTo(DeliveryStatus.CLOSED);
    }

    @Test
    void shouldAttachSignatureOnlyToDeliveredStep() {
        final Delivery delivery = closedDelivery();
        final SignatureId signatureId = new SignatureId(3L);

        delivery.attachSignature(stepId(delivery, 3), signatureId);

        assertThat(delivery.snapshot().steps().getLast().signatureId()).isEqualTo(signatureId);
        assertThatThrownBy(() -> delivery.attachSignature(stepId(delivery, 2), signatureId))
                .isInstanceOf(DeliveryModificationException.class);
    }

    @Test
    void shouldIgnoreHandoverReportedBeforeManualCompletion() {
        final Delivery delivery = signedDelivery();

        delivery.notifyCompletedManually(BY_DEPARTMENT, at(5));
        final DeliverySnapshot completed = delivery.snapshot();
        delivery.notifySentOut(BY_COURIER, at(4));
        delivery.notifyDelivered(new SignatureId(3L), null, BY_COURIER, at(6));

        assertThat(completed.status()).isEqualTo(DeliveryStatus.CLOSED);
        assertThat(delivery.snapshot()).isEqualTo(completed);
        assertThatThrownBy(() -> delivery.notifyCompletedManually(BY_DEPARTMENT, at(7)))
                .isInstanceOf(DeliveryModificationException.class);
    }

    @Test
    void shouldKeepConsolidatedDeliveryWhenItIsCanceledManually() {
        final Delivery delivery = shipmentDelivery();
        delivery.notifyConsolidated(at(1));

        delivery.notifyCanceledManually(at(2));

        assertThat(delivery.isConsolidated()).isTrue();
    }

    @Test
    void shouldReassignCarrierOfStep() {
        final Delivery delivery = failedDelivery();

        delivery.reassignStepCarrier(stepId(delivery, 2), OTHER_COURIER);

        assertThat(delivery.snapshot().steps().getLast().carrier()).isEqualTo(OTHER_COURIER);
    }

    @Test
    void shouldRequireRecipientSignatureOnlyWhenConditionsSaySo() {
        assertThatThrownBy(() -> signedDelivery().ensureRecipientSignature(false))
                .isInstanceOf(DeliveryModificationException.class);
        assertThatCode(() -> signedDelivery().ensureRecipientSignature(true)).doesNotThrowAnyException();
        assertThatCode(() -> shipmentDelivery().ensureRecipientSignature(false)).doesNotThrowAnyException();
    }

    @Test
    void shouldChangeRouteOnlyBeforePickup() {
        final DepartmentId newOrigin = new DepartmentId(9L);
        final DeliveryOrigin origin = new DeliveryOrigin(newOrigin, PickupMethod.DEPARTMENT, null);
        final DeliveryDestination destination = new DeliveryDestination(newOrigin, DeliveryMethod.COURIER, null);
        final DeliveryConditions conditions = new DeliveryConditions(true, null, null);
        final Delivery created = shipmentDelivery();
        final Delivery collected = shipmentDelivery();
        collected.notifyCollected(BY_COURIER, at(1));
        final Delivery accepted = shipmentDelivery();
        accepted.notifyAcceptedAtDepartment(ORIGIN, BY_DEPARTMENT, at(1));

        created.changePlan(origin, destination, conditions);

        assertThat(created.snapshot().currentDepartmentId()).isEqualTo(newOrigin);
        assertThat(created.snapshot().status()).isEqualTo(DeliveryStatus.CREATED);
        for (final Delivery delivery : List.of(collected, accepted)) {
            final DeliverySnapshot before = delivery.snapshot();
            assertThatThrownBy(() -> delivery.changePlan(origin, before.destination(), conditions))
                    .isInstanceOf(DeliveryModificationException.class);
            assertThatThrownBy(() -> delivery.changePlan(before.origin(), destination, conditions))
                    .isInstanceOf(DeliveryModificationException.class);
            assertThat(delivery.snapshot()).isEqualTo(before);

            delivery.changePlan(before.origin(), before.destination(), conditions);
            assertThat(delivery.snapshot().conditions()).isEqualTo(conditions);
        }
    }

    @Test
    void shouldChangeDestinationDepartmentOnlyOfCourierDelivery() {
        final DepartmentId newDestination = new DepartmentId(9L);
        final Delivery courier = shipmentDelivery();
        final Delivery pickupPoint = delivery(SHIPMENT, PickupMethod.COURIER, DeliveryMethod.PICKUP_POINT, false);
        final Delivery pallet = palletDelivery();

        List.of(courier, pickupPoint, pallet)
                .forEach(delivery -> delivery.changeDestinationDepartment(newDestination, at(1)));

        assertThat(courier.snapshot().destination().departmentId()).isEqualTo(newDestination);
        assertThat(pickupPoint.snapshot().destination().departmentId()).isEqualTo(DESTINATION);
        assertThat(pallet.snapshot().destination().departmentId()).isEqualTo(DESTINATION);
    }

    @Test
    void shouldKeepDestinationDepartmentWhenNewOneIsUnknown() {
        final Delivery delivery = shipmentDelivery();

        delivery.changeDestinationDepartment(null, at(1));

        assertThat(delivery.snapshot().destination().departmentId()).isEqualTo(DESTINATION);
    }

    @Test
    void shouldRestoreDeliveryWithHistoricalStep() {
        final DeliverySnapshot source = failedDelivery().snapshot();
        final List<DeliveryStepSnapshot> steps = new ArrayList<>(source.steps());
        steps.add(new DeliveryStepSnapshot(DeliveryStepId.generate(), 3, DeliveryStepStatus.UNKNOWN, null, null,
                OCCURRED_AT, null, null, null, null, null));
        final DeliveryState state = new DeliveryState(new DeliverySnapshot(source.deliveryId(), source.target(),
                source.status(), null, source.origin(), source.destination(), source.carrier(), source.collectedBy(),
                source.currentDepartmentId(), source.acceptedAt(), source.conditions(), source.createdAt(), null,
                steps), new DeliveryRequestTimes(REQUESTED_AT, null), 4L);

        assertThat(Delivery.rehydrate(state).state()).isEqualTo(state);
    }

    private static Instant at(final int second) {
        return REQUESTED_AT.plusSeconds(second);
    }

    @Test
    void shouldAssignCourierToAwaitingDeliveryWithoutChangingStatus() {
        final Delivery delivery = awaitingCourierAtDestination(new ShipmentId(1L));
        final DeliverySnapshot awaiting = delivery.snapshot();

        delivery.assignAwaitingCourier(COURIER);

        assertThat(delivery.snapshot().carrier()).isEqualTo(COURIER);
        assertThat(delivery.snapshot().status()).isEqualTo(awaiting.status());
        assertThat(delivery.snapshot().steps()).isEqualTo(awaiting.steps());
        assertThat(delivery.isAwaitingCourierAtDestination()).isFalse();
    }

    @Test
    void shouldRefuseToAssignCourierToDeliveryThatIsNotAwaitingOne() {
        final Delivery inTransit = shipmentDelivery();
        final Delivery assigned = assignedTo(new ShipmentId(1L), OTHER_COURIER.supplierId());

        Stream.of(inTransit, assigned, closedDelivery()).forEach(delivery ->
                assertThatThrownBy(() -> delivery.assignAwaitingCourier(COURIER))
                        .isInstanceOf(DeliveryModificationException.class));

        assertThat(inTransit.snapshot().carrier()).isNull();
        assertThat(assigned.snapshot().carrier().supplierId()).isEqualTo(OTHER_COURIER.supplierId());
    }

    @Test
    void shouldKeepStatusWhenDispatcherAssignsAndUnassignsCourier() {
        final Delivery delivery = awaitingCourierAtDestination(new ShipmentId(1L));
        final DeliveryStatus status = delivery.snapshot().status();

        delivery.assignCourier(COURIER);
        assertThat(delivery.snapshot().status()).isEqualTo(status);

        delivery.assignCourier(null);
        assertThat(delivery.snapshot().status()).isEqualTo(status);
        assertThat(delivery.isAwaitingCourierAtDestination()).isTrue();
    }

    @Test
    void shouldTransferDeliveryOnlyFromGivenCourier() {
        final Delivery held = assignedTo(new ShipmentId(1L), COURIER.supplierId());
        final Delivery withoutCourier = shipmentDelivery();

        held.transferToCourier(null, OTHER_COURIER);
        assertThat(held.snapshot().carrier().supplierId()).isEqualTo(COURIER.supplierId());

        held.transferToCourier(COURIER.supplierId(), OTHER_COURIER);
        assertThat(held.snapshot().carrier()).isEqualTo(OTHER_COURIER);

        held.transferToCourier(OTHER_COURIER.supplierId(), null);
        assertThat(held.snapshot().carrier()).isNull();

        withoutCourier.transferToCourier(null, COURIER);
        assertThat(withoutCourier.snapshot().carrier()).isEqualTo(COURIER);
    }

    @Test
    void shouldNotTransferFinishedDelivery() {
        final Delivery canceled = canceledDelivery();

        canceled.transferToCourier(null, COURIER);

        assertThat(canceled.snapshot().carrier()).isNull();
    }

    @Test
    void shouldReplaceOnlyTransferredDepartment() {
        final DepartmentId target = new DepartmentId(8L);
        final Delivery fromOrigin = shipmentDelivery();
        final Delivery fromDestination = shipmentDelivery();

        fromOrigin.transferDepartment(ORIGIN, target, STEP_REQUESTED_AT);
        fromDestination.transferDepartment(DESTINATION, target, STEP_REQUESTED_AT);

        assertThat(fromOrigin.snapshot().origin().departmentId()).isEqualTo(target);
        assertThat(fromOrigin.snapshot().destination().departmentId()).isEqualTo(DESTINATION);
        assertThat(fromDestination.snapshot().origin().departmentId()).isEqualTo(ORIGIN);
        assertThat(fromDestination.snapshot().destination().departmentId()).isEqualTo(target);
    }
}
