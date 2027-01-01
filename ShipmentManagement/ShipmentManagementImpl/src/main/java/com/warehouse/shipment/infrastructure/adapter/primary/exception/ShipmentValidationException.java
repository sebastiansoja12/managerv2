package com.warehouse.shipment.infrastructure.adapter.primary.exception;

import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;

import com.warehouse.commonassets.exception.ProblemCode;
import com.warehouse.exceptionhandler.exception.RestException;
import com.warehouse.commonassets.publicapi.PublicApiProblem;

public class ShipmentValidationException extends RestException {

    private final List<String> validationErrors;

    public ShipmentValidationException(final List<String> errors, final HttpStatus httpStatus) {
        super(ProblemCode.SHIPMENT_VALIDATION, httpStatus.value(), String.join(", ", errors),
                Map.of(PublicApiProblem.ERRORS_PROPERTY, List.copyOf(errors)));
        this.validationErrors = errors;
    }

    public List<String> getValidationErrors() {
        return validationErrors;
    }
}
