package com.warehouse.deliverynetwork.application.exception;

import com.warehouse.commonassets.exception.ProblemCode;
import com.warehouse.commonassets.exception.ProblemDetailsException;
import com.warehouse.commonassets.identificator.TrackingNumber;

public class ShipmentOriginDepartmentNotAssignedException extends ProblemDetailsException {

    public ShipmentOriginDepartmentNotAssignedException(final TrackingNumber trackingNumber) {
        super(ProblemCode.SHIPMENT_ORIGIN_DEPARTMENT_NOT_ASSIGNED, 422, "Shipment " + trackingNumber.value() + " has not been handed over to an origin department yet");
    }
}
