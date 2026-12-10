package com.warehouse.supplier.infrastructure.adapter.secondary.exception;

import com.warehouse.commonassets.exception.ProblemCode;

public class TechnicalException extends InfrastructureException {
    public TechnicalException(String message) {
        super(ProblemCode.SUPPLIER_INFRASTRUCTURE_FAILURE, message);
    }
}
