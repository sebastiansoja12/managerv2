package com.warehouse.billing.pricing.domain.exception;

import com.warehouse.commonassets.exception.ProblemCode;
import com.warehouse.commonassets.exception.ProblemDetailsException;

public class ShipmentNotPriceableException extends ProblemDetailsException {

    public ShipmentNotPriceableException(final String message) {
        super(ProblemCode.SHIPMENT_NOT_PRICEABLE, 422, message);
    }
}
