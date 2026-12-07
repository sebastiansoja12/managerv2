package com.warehouse.deliveryreturn.infrastructure.adapter.secondary.exception;

import com.warehouse.commonassets.exception.ProblemCode;

public class SupplierValidationException extends BusinessException {
    public SupplierValidationException(Integer code, String msg) {
        super(ProblemCode.SUPPLIER_VALIDATION, code, msg);
    }
}
