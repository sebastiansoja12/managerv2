package com.warehouse.deliverynetwork.application.exception;

import com.warehouse.commonassets.exception.ProblemCode;
import com.warehouse.commonassets.exception.ProblemDetailsException;
import com.warehouse.commonassets.identificator.TrackingNumber;

public class ShipmentDestinationDepartmentNotAssignedException extends ProblemDetailsException {

    public ShipmentDestinationDepartmentNotAssignedException(final TrackingNumber trackingNumber) {
        super(ProblemCode.SHIPMENT_DESTINATION_DEPARTMENT_NOT_ASSIGNED, 422, "Shipment " + trackingNumber.value() + " has no destination department assigned yet");
    }
}
