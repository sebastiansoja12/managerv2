package com.warehouse.supplier.domain.exception;

import com.warehouse.commonassets.exception.ProblemCode;

public class SupplierNotFoundException extends BusinessException {

    public SupplierNotFoundException(final String message) {
        super(ProblemCode.SUPPLIER_NOT_FOUND, message);
    }
}
