package com.warehouse.fleettracking.domain.exception;

import com.warehouse.commonassets.exception.ProblemCode;
import com.warehouse.commonassets.exception.ProblemDetailsException;

public class FleetTrackingException extends ProblemDetailsException {

    public enum Reason {
        INVALID_REQUEST(400, ProblemCode.FLEET_TRACKING_INVALID_REQUEST),
        ACCESS_DENIED(403, ProblemCode.FLEET_TRACKING_ACCESS_DENIED),
        NOT_FOUND(404, ProblemCode.FLEET_TRACKING_NOT_FOUND),
        CONFLICT(409, ProblemCode.FLEET_TRACKING_CONFLICT);

        private final int status;
        private final ProblemCode code;

        Reason(final int status, final ProblemCode code) {
            this.status = status;
            this.code = code;
        }
    }

    private final Reason reason;

    public FleetTrackingException(final Reason reason, final String message) {
        super(reason.code, reason.status, message);
        this.reason = reason;
    }

    public Reason reason() {
        return reason;
    }
}
