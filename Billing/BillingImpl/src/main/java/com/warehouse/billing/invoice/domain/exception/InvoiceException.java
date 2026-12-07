package com.warehouse.billing.invoice.domain.exception;

import com.warehouse.commonassets.exception.ProblemCode;
import com.warehouse.commonassets.exception.ProblemDetailsException;

public class InvoiceException extends ProblemDetailsException {

    public enum Reason {
        INVALID_REQUEST(400, ProblemCode.INVOICE_INVALID_REQUEST),
        NOT_FOUND(404, ProblemCode.INVOICE_NOT_FOUND),
        ILLEGAL_STATE(409, ProblemCode.INVOICE_ILLEGAL_STATE);

        private final int status;
        private final ProblemCode code;

        Reason(final int status, final ProblemCode code) {
            this.status = status;
            this.code = code;
        }
    }

    private final Reason reason;

    public InvoiceException(final Reason reason, final String message) {
        super(reason.code, reason.status, message);
        this.reason = reason;
    }

    public Reason reason() {
        return reason;
    }
}
