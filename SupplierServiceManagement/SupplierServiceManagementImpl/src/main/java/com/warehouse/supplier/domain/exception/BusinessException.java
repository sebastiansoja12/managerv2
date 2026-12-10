package com.warehouse.supplier.domain.exception;

import com.warehouse.commonassets.exception.ProblemCode;

public class BusinessException extends DomainException {
    protected BusinessException(final ProblemCode code, final String message) {
        super(code, message);
    }
}
