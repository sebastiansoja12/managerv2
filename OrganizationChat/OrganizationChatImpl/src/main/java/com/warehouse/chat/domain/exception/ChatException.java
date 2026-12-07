package com.warehouse.chat.domain.exception;

import com.warehouse.commonassets.exception.ProblemCode;
import com.warehouse.commonassets.exception.ProblemDetailsException;

public class ChatException extends ProblemDetailsException {

    public enum Reason {
        INVALID_REQUEST(400, ProblemCode.CHAT_INVALID_REQUEST),
        ACCESS_DENIED(403, ProblemCode.CHAT_ACCESS_DENIED),
        NOT_FOUND(404, ProblemCode.CHAT_NOT_FOUND),
        CONFLICT(409, ProblemCode.CHAT_CONFLICT);

        private final int status;
        private final ProblemCode code;

        Reason(final int status, final ProblemCode code) {
            this.status = status;
            this.code = code;
        }
    }

    private final Reason reason;

    public ChatException(final Reason reason, final String message) {
        super(reason.code, reason.status, message);
        this.reason = reason;
    }

    public Reason reason() {
        return reason;
    }
}
