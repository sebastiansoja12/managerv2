package com.warehouse.supplier.domain.exception;

import com.warehouse.commonassets.exception.ProblemCode;

public class SupplierAlreadyExistsException extends BusinessException {
    public SupplierAlreadyExistsException(final String message) {
        super(ProblemCode.SUPPLIER_ALREADY_EXISTS, message);
    }
}
