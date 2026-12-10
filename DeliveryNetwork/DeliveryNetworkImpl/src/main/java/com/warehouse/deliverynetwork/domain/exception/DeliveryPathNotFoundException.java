package com.warehouse.deliverynetwork.domain.exception;

import com.warehouse.commonassets.exception.ProblemCode;
import com.warehouse.commonassets.exception.ProblemDetailsException;
import com.warehouse.commonassets.identificator.DepartmentId;

public class DeliveryPathNotFoundException extends ProblemDetailsException {

    public DeliveryPathNotFoundException(final DepartmentId sourceDepartmentId,
                                         final DepartmentId targetDepartmentId) {
        super(ProblemCode.DELIVERY_PATH_NOT_FOUND, 422, "Delivery path does not exist between departments: "
                + sourceDepartmentId.getValue()
                + " -> "
                + targetDepartmentId.getValue());
    }
}
