package com.warehouse.logisticsdelivery.domain;

import com.warehouse.commonassets.enumeration.DeliveryStatus;
import com.warehouse.commonassets.identificator.DepartmentId;
import com.warehouse.commonassets.identificator.ShipmentId;
import com.warehouse.commonassets.identificator.SupplierId;
import com.warehouse.commonassets.identificator.VehicleId;
import com.warehouse.logisticsdelivery.domain.exception.DeliveryModificationException;
import com.warehouse.logisticsdelivery.domain.model.Delivery;
import org.junit.jupiter.api.Test;

import static com.warehouse.logisticsdelivery.CourierAssignmentFixture.ARRIVED_AT;
import static com.warehouse.logisticsdelivery.CourierAssignmentFixture.assignedTo;
import static com.warehouse.logisticsdelivery.CourierAssignmentFixture.awaitingCourierAtDestination;
import static com.warehouse.logisticsdelivery.CourierAssignmentFixture.inTransit;
import static com.warehouse.logisticsdelivery.CourierAssignmentFixture.lastScannedWith;
import static com.warehouse.logisticsdelivery.DeliveryFixture.DESTINATION_DEPARTMENT_ID;
import static com.warehouse.logisticsdelivery.DeliveryFixture.USER_ID;
import static com.warehouse.logisticsdelivery.DeliveryFixture.courierShipmentDelivery;
import static com.warehouse.logisticsdelivery.DeliveryFixture.localCourierShipmentDelivery;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class DeliveryCourierAssignmentTest {

    private static final SupplierId SUPPLIER_ID = new SupplierId(11L);
    private static final VehicleId VEHICLE_ID = new VehicleId(21L);

    @Test
    void shouldAssignCourierWhenDeliveryAwaitsCourierAtDestination() {
        final Delivery delivery = awaitingCourierAtDestination("d-1", new ShipmentId(1L));

        delivery.assignCourier(SUPPLIER_ID, VEHICLE_ID);

        assertThat(delivery.getSupplierId()).isEqualTo(SUPPLIER_ID);
        assertThat(delivery.getVehicleId()).isEqualTo(VEHICLE_ID);
        assertThat(delivery.isAwaitingCourierAtDestination()).isFalse();
    }

    @Test
    void shouldKeepExistingCourierAssignment() {
        final SupplierId existingSupplier = new SupplierId(99L);
        final Delivery delivery = assignedTo("d-1", new ShipmentId(1L), existingSupplier);

        delivery.assignCourier(SUPPLIER_ID, VEHICLE_ID);

        assertThat(delivery.getSupplierId()).isEqualTo(existingSupplier);
    }

    @Test
    void shouldRejectCourierAssignmentWhenDeliveryIsNotInDestinationDepartment() {
        final Delivery delivery = inTransit("d-1", new ShipmentId(1L));

        assertThatThrownBy(() -> delivery.assignCourier(SUPPLIER_ID, VEHICLE_ID))
                .isInstanceOf(DeliveryModificationException.class);
        assertThat(delivery.getSupplierId()).isNull();
    }

    @Test
    void shouldNotAwaitCourierWhenLastScanIsNotDepot() {
        final Delivery delivery = lastScannedWith("d-1", new ShipmentId(1L), DeliveryStatus.RETURN);

        assertThat(delivery.isAwaitingCourierAtDestination()).isFalse();
    }

    @Test
    void shouldResolveArrivalTimeInCurrentDepartment() {
        final Delivery delivery = awaitingCourierAtDestination("d-1", new ShipmentId(1L));

        assertThat(delivery.getCurrentDepartmentSince()).isEqualTo(ARRIVED_AT);
    }

    @Test
    void shouldNotAwaitCourierWhenLocalShipmentWasNotAcceptedAtDepartment() {
        final Delivery delivery = localCourierShipmentDelivery(new ShipmentId(1L));

        assertThat(delivery.isInDestinationDepartment()).isTrue();
        assertThat(delivery.isAwaitingCourierAtDestination()).isFalse();
    }

    @Test
    void shouldAwaitCourierWhenShipmentWasAcceptedAtDestinationDepartment() {
        final Delivery delivery = localCourierShipmentDelivery(new ShipmentId(1L));

        delivery.acceptAtDepartment(DESTINATION_DEPARTMENT_ID, USER_ID);

        assertThat(delivery.isAwaitingCourierAtDestination()).isTrue();
        assertThat(delivery.getCurrentDepartmentSince()).isEqualTo(delivery.getCurrentDepartmentAcceptedAt());
    }

    @Test
    void shouldKeepFirstAcceptanceTimeWhenAcceptedAgainInSameDepartment() {
        final Delivery delivery = awaitingCourierAtDestination("d-1", new ShipmentId(1L));

        delivery.acceptAtDepartment(DESTINATION_DEPARTMENT_ID, USER_ID);

        assertThat(delivery.getCurrentDepartmentAcceptedAt()).isEqualTo(ARRIVED_AT);
    }

    @Test
    void shouldRecordNewAcceptanceWhenAcceptedInAnotherDepartment() {
        final Delivery delivery = awaitingCourierAtDestination("d-1", new ShipmentId(1L));

        delivery.acceptAtDepartment(new DepartmentId(78L), USER_ID);

        assertThat(delivery.getCurrentDepartmentAcceptedAt()).isAfter(ARRIVED_AT);
        assertThat(delivery.isAwaitingCourierAtDestination()).isFalse();
    }

    @Test
    void shouldSendOutDeliveryAssignedToCourier() {
        final Delivery delivery = assignedTo("d-1", new ShipmentId(1L), SUPPLIER_ID);

        delivery.sendOut(USER_ID);

        assertThat(delivery.getDeliverySteps()).last()
                .satisfies(step -> {
                    assertThat(step.deliveryStatus()).isEqualTo(DeliveryStatus.DELIVERY);
                    assertThat(step.supplierId()).isEqualTo(SUPPLIER_ID);
                    assertThat(step.departmentId()).isEqualTo(DESTINATION_DEPARTMENT_ID);
                });
        assertThat(delivery.getCurrentDepartmentAcceptedAt()).isEqualTo(ARRIVED_AT);
    }

    @Test
    void shouldRecordDeliveringCourierWithoutChangingAssignedCourier() {
        final SupplierId deliveringSupplierId = new SupplierId(12L);
        final Delivery delivery = assignedTo("d-1", new ShipmentId(1L), SUPPLIER_ID);
        delivery.sendOut(USER_ID);

        delivery.acceptAtDepartment(DESTINATION_DEPARTMENT_ID, USER_ID, deliveringSupplierId);

        assertThat(delivery.getSupplierId()).isEqualTo(SUPPLIER_ID);
        assertThat(delivery.getDeliverySteps()).last()
                .satisfies(step -> assertThat(step.supplierId()).isEqualTo(deliveringSupplierId));
    }

    @Test
    void shouldNotRecordSendOutTwice() {
        final Delivery delivery = assignedTo("d-1", new ShipmentId(1L), SUPPLIER_ID);
        delivery.sendOut(USER_ID);
        final int steps = delivery.getDeliverySteps().size();

        delivery.sendOut(USER_ID);

        assertThat(delivery.getDeliverySteps()).hasSize(steps);
    }

    @Test
    void shouldRecordReturnToDepartmentWhenSentOutDeliveryIsAccepted() {
        final Delivery delivery = assignedTo("d-1", new ShipmentId(1L), SUPPLIER_ID);
        delivery.sendOut(USER_ID);
        final int steps = delivery.getDeliverySteps().size();

        delivery.acceptAtDepartment(DESTINATION_DEPARTMENT_ID, USER_ID);

        assertThat(delivery.getDeliverySteps()).hasSize(steps + 1).last()
                .satisfies(step -> {
                    assertThat(step.deliveryStatus()).isEqualTo(DeliveryStatus.DEPOT);
                    assertThat(step.departmentId()).isEqualTo(DESTINATION_DEPARTMENT_ID);
                    assertThat(step.userId()).isEqualTo(USER_ID);
                    assertThat(step.token()).isNull();
                });
        assertThat(delivery.getSupplierId()).isEqualTo(SUPPLIER_ID);
        assertThat(delivery.getCurrentDepartmentAcceptedAt()).isAfter(ARRIVED_AT);
    }

    @Test
    void shouldRecordSecondSendOutAfterReturnToDepartment() {
        final Delivery delivery = assignedTo("d-1", new ShipmentId(1L), SUPPLIER_ID);
        delivery.sendOut(USER_ID);
        delivery.acceptAtDepartment(DESTINATION_DEPARTMENT_ID, USER_ID);

        delivery.sendOut(USER_ID);

        assertThat(delivery.getDeliverySteps())
                .filteredOn(step -> step.deliveryStatus() == DeliveryStatus.DELIVERY)
                .hasSize(2);
    }

    @Test
    void shouldNotRecordStepWhenDeliveryWasNotSentOut() {
        final Delivery delivery = awaitingCourierAtDestination("d-1", new ShipmentId(1L));
        final int steps = delivery.getDeliverySteps().size();

        delivery.acceptAtDepartment(DESTINATION_DEPARTMENT_ID, USER_ID);

        assertThat(delivery.getDeliverySteps()).hasSize(steps);
    }

    @Test
    void shouldRejectSendOutWithoutAssignedCourier() {
        final Delivery delivery = awaitingCourierAtDestination("d-1", new ShipmentId(1L));

        assertThatThrownBy(() -> delivery.sendOut(USER_ID))
                .isInstanceOf(DeliveryModificationException.class);
    }

    @Test
    void shouldUseCreationTimeWhenNoDepartmentWasScanned() {
        final Delivery delivery = courierShipmentDelivery(new ShipmentId(1L));

        assertThat(delivery.getCurrentDepartmentSince()).isEqualTo(delivery.getCreatedAt());
    }
}
