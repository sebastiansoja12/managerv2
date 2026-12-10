package com.warehouse.auth.domain.exception;

import com.warehouse.commonassets.exception.ProblemCode;
import com.warehouse.commonassets.exception.ProblemDetailsException;

import java.util.Map;

public class ImpersonationConsentRequiredException extends ProblemDetailsException {

    public static final String NONE = "NONE";

    private final String reason;

    public ImpersonationConsentRequiredException(final String reason) {
        super(ProblemCode.valueOf("CONSENT_" + reason), 403,
                "Operator has not granted access for impersonation (" + reason + ")",
                Map.of("reason", "CONSENT_" + reason));
        this.reason = reason;
    }

    public String getReason() {
        return reason;
    }
}
