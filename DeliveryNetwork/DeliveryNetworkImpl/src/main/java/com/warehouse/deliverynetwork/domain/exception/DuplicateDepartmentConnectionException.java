package com.warehouse.deliverynetwork.domain.exception;

import com.warehouse.commonassets.exception.ProblemCode;
import com.warehouse.commonassets.exception.ProblemDetailsException;
import com.warehouse.deliverynetwork.domain.vo.DepartmentConnection;

public class DuplicateDepartmentConnectionException extends ProblemDetailsException {

    public DuplicateDepartmentConnectionException(final DepartmentConnection connection) {
        super(ProblemCode.DUPLICATE_DEPARTMENT_CONNECTION, 400, "Duplicate department connection: "
                + connection.firstDepartmentId().getValue()
                + (connection.bidirectional() ? " <-> " : " -> ")
                + connection.secondDepartmentId().getValue());
    }
}
