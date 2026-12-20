package com.warehouse.logistics.domain.exception;

import com.warehouse.commonassets.exception.ProcessException;
import com.warehouse.commonassets.exception.ProcessFailureDetails;

public class DeliveryAttemptLimitReachedException extends ProcessException {

    public DeliveryAttemptLimitReachedException(final ProcessFailureDetails processFailureDetails) {
        super(processFailureDetails);
    }
}
