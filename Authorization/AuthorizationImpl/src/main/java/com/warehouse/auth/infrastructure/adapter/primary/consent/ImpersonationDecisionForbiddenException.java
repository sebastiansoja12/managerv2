package com.warehouse.auth.infrastructure.adapter.primary.consent;

import com.warehouse.commonassets.exception.ProblemCode;
import com.warehouse.commonassets.exception.ProblemDetailsException;

class ImpersonationDecisionForbiddenException extends ProblemDetailsException {

    ImpersonationDecisionForbiddenException() {
        super(ProblemCode.IMPERSONATION_DECISION_FORBIDDEN, 403,
                "Impersonation consent cannot be decided during impersonation");
    }
}
