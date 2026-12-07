package com.warehouse.billing.pricing.domain.exception;

import com.warehouse.commonassets.exception.ProblemCode;
import com.warehouse.commonassets.exception.ProblemDetailsException;

public class PriceListException extends ProblemDetailsException {

    public enum Reason {
        INVALID_REQUEST(400, ProblemCode.PRICE_LIST_INVALID_REQUEST),
        NOT_FOUND(404, ProblemCode.PRICE_LIST_NOT_FOUND);

        private final int status;
        private final ProblemCode code;

        Reason(final int status, final ProblemCode code) {
            this.status = status;
            this.code = code;
        }
    }

    private final Reason reason;

    public PriceListException(final Reason reason, final String message) {
        super(reason.code, reason.status, message);
        this.reason = reason;
    }

    public Reason reason() {
        return reason;
    }
}
