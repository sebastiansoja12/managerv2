package com.warehouse.platformadministration.domain.exception;

import com.warehouse.commonassets.exception.ProblemCode;
import com.warehouse.commonassets.exception.ProblemDetailsException;
import com.warehouse.eventoutbox.system.SystemVariableKey;

public class SystemVariableNotFoundException extends ProblemDetailsException {

    public SystemVariableNotFoundException(final SystemVariableKey key) {
        super(ProblemCode.SYSTEM_VARIABLE_NOT_FOUND, 404, "Unknown system variable: " + key.value());
    }
}
