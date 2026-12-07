package com.warehouse.organisationstructure.subscription.domain.exception;

import com.warehouse.commonassets.exception.ProblemCode;
import com.warehouse.commonassets.exception.ProblemDetailsException;

public class PlatformOwnerRequiredException extends ProblemDetailsException {

    public PlatformOwnerRequiredException() {
        super(ProblemCode.PLATFORM_OWNER_REQUIRED, 403,
                "Subscription can be managed only by a platform owner outside impersonation");
    }
}
