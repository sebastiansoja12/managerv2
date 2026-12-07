package com.warehouse.supplier.domain.exception;

import com.warehouse.commonassets.exception.ProblemCode;
import com.warehouse.commonassets.exception.ProblemDetailsException;

public class SupplierDepartmentAccessDeniedException extends ProblemDetailsException {

    public SupplierDepartmentAccessDeniedException(final String message) {
        super(ProblemCode.SUPPLIER_DEPARTMENT_ACCESS_DENIED, 403, message);
    }
}
