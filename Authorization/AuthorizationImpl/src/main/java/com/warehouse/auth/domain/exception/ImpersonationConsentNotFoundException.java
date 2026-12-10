package com.warehouse.auth.domain.exception;

import com.warehouse.commonassets.exception.ProblemCode;
import com.warehouse.commonassets.exception.ProblemDetailsException;

public class ImpersonationConsentNotFoundException extends ProblemDetailsException {

    public ImpersonationConsentNotFoundException(final Long consentId) {
        super(ProblemCode.IMPERSONATION_CONSENT_NOT_FOUND, 404, "Impersonation consent " + consentId + " was not found");
    }
}
