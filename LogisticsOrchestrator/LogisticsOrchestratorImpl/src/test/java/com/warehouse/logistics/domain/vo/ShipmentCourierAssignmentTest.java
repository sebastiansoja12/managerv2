package com.warehouse.logistics.domain.vo;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;

import com.warehouse.commonassets.identificator.DepartmentId;
import com.warehouse.commonassets.identificator.ShipmentId;
import com.warehouse.commonassets.identificator.SupplierId;
import com.warehouse.logistics.domain.exception.ShipmentNotAssignedToCourierException;

class ShipmentCourierAssignmentTest {

    private static final ShipmentId SHIPMENT_ID = new ShipmentId(100L);
    private static final SupplierId COURIER_ID = new SupplierId(11L);
    private static final DepartmentId DESTINATION_DEPARTMENT_ID = new DepartmentId(5L);

    @Test
    void shouldAllowAssignedCourierInDestinationDepartment() {
        final ShipmentCourierAssignment assignment = new ShipmentCourierAssignment(SHIPMENT_ID, COURIER_ID,
                DESTINATION_DEPARTMENT_ID, DESTINATION_DEPARTMENT_ID);

        assertThatCode(() -> assignment.ensureCanBeSentOutBy(COURIER_ID)).doesNotThrowAnyException();
    }

    @Test
    void shouldRejectCourierWhenShipmentIsAssignedToAnotherCourier() {
        final ShipmentCourierAssignment assignment = new ShipmentCourierAssignment(SHIPMENT_ID, new SupplierId(99L),
                DESTINATION_DEPARTMENT_ID, DESTINATION_DEPARTMENT_ID);

        assertThatThrownBy(() -> assignment.ensureCanBeSentOutBy(COURIER_ID))
                .isInstanceOf(ShipmentNotAssignedToCourierException.class)
                .hasMessage("Shipment 100 is not assigned to the courier");
    }

    @Test
    void shouldRejectCourierWhenShipmentHasNoCourier() {
        final ShipmentCourierAssignment assignment = new ShipmentCourierAssignment(SHIPMENT_ID, null,
                DESTINATION_DEPARTMENT_ID, DESTINATION_DEPARTMENT_ID);

        assertThatThrownBy(() -> assignment.ensureCanBeSentOutBy(COURIER_ID))
                .isInstanceOf(ShipmentNotAssignedToCourierException.class);
    }

    @Test
    void shouldRejectCourierWhenShipmentIsNotInDestinationDepartment() {
        final ShipmentCourierAssignment assignment = new ShipmentCourierAssignment(SHIPMENT_ID, COURIER_ID,
                new DepartmentId(3L), DESTINATION_DEPARTMENT_ID);

        assertThatThrownBy(() -> assignment.ensureCanBeSentOutBy(COURIER_ID))
                .isInstanceOf(ShipmentNotAssignedToCourierException.class)
                .hasMessage("Shipment 100 is not in its destination department");
    }
}
