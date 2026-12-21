package com.warehouse.deliveryreturn.domain.exception;

import com.warehouse.commonassets.exception.ProcessException;
import com.warehouse.commonassets.exception.ProcessFailureDetails;

public class WrongDeliveryStatusException extends ProcessException {

    public WrongDeliveryStatusException(final ProcessFailureDetails processFailureDetails) {
        super(processFailureDetails);
    }
}
