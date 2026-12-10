package com.warehouse.billing.customer.domain.exception;

import com.warehouse.commonassets.exception.ProblemCode;
import com.warehouse.commonassets.exception.ProblemDetailsException;

public class BillingCustomerException extends ProblemDetailsException {

    public enum Reason {
        NOT_FOUND(404, ProblemCode.BILLING_CUSTOMER_NOT_FOUND),
        DUPLICATE(409, ProblemCode.BILLING_CUSTOMER_DUPLICATE),
        NOT_ACTIVE(403, ProblemCode.BILLING_CUSTOMER_NOT_ACTIVE);

        private final int status;
        private final ProblemCode code;

        Reason(final int status, final ProblemCode code) {
            this.status = status;
            this.code = code;
        }
    }

    private final Reason reason;

    public BillingCustomerException(final Reason reason, final String message) {
        super(reason.code, reason.status, message);
        this.reason = reason;
    }

    public Reason reason() {
        return reason;
    }
}
