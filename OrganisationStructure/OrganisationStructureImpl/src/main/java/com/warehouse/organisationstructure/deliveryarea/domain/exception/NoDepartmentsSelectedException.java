package com.warehouse.organisationstructure.deliveryarea.domain.exception;

import com.warehouse.commonassets.exception.ProblemCode;

public class NoDepartmentsSelectedException extends DeliveryAreaException {

    public NoDepartmentsSelectedException() {
        super(400, ProblemCode.NO_DEPARTMENTS, "Select at least one department");
    }
}
