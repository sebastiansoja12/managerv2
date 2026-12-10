package com.warehouse.platformadministration.domain.exception;

import com.warehouse.commonassets.exception.ProblemCode;
import com.warehouse.commonassets.exception.ProblemDetailsException;

public class PlatformActorRequiredException extends ProblemDetailsException {

    public PlatformActorRequiredException() {
        super(ProblemCode.PLATFORM_ACTOR_REQUIRED, 403, "Authenticated platform owner is required");
    }
}
