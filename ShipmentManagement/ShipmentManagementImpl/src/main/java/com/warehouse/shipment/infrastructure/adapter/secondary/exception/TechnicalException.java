package com.warehouse.shipment.infrastructure.adapter.secondary.exception;

import org.springframework.http.HttpStatusCode;

import com.warehouse.commonassets.exception.ProblemCode;
import com.warehouse.commonassets.exception.ProblemDetailsException;

public class TechnicalException extends ProblemDetailsException {

    public TechnicalException(final HttpStatusCode code, final String message) {
        super(ProblemCode.SHIPMENT_TECHNICAL_FAILURE, code.value(), message);
    }
}
