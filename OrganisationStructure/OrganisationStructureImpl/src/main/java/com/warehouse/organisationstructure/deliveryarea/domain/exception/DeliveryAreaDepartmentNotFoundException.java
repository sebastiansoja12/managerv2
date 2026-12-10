package com.warehouse.organisationstructure.deliveryarea.domain.exception;

import com.warehouse.commonassets.exception.ProblemCode;
import com.warehouse.commonassets.identificator.DepartmentId;

public class DeliveryAreaDepartmentNotFoundException extends DeliveryAreaException {

    public DeliveryAreaDepartmentNotFoundException(final DepartmentId departmentId) {
        super(404, ProblemCode.DEPARTMENT_NOT_FOUND, "Department " + departmentId.getValue() + " was not found");
    }
}
