package com.warehouse.billing.payment.domain.exception;

import com.warehouse.commonassets.exception.ProblemCode;
import com.warehouse.commonassets.exception.ProblemDetailsException;

public class PaymentException extends ProblemDetailsException {

    public enum Reason {
        INVALID_REQUEST(400, ProblemCode.PAYMENT_INVALID_REQUEST),
        NOT_FOUND(404, ProblemCode.PAYMENT_NOT_FOUND),
        FORBIDDEN(403, ProblemCode.PAYMENT_FORBIDDEN),
        ILLEGAL_STATE(409, ProblemCode.PAYMENT_ILLEGAL_STATE),
        GATEWAY_FAILURE(502, ProblemCode.PAYMENT_GATEWAY_FAILURE);

        private final int status;
        private final ProblemCode code;

        Reason(final int status, final ProblemCode code) {
            this.status = status;
            this.code = code;
        }
    }

    private final Reason reason;

    public PaymentException(final Reason reason, final String message) {
        super(reason.code, reason.status, message);
        this.reason = reason;
    }

    public Reason reason() {
        return reason;
    }
}
