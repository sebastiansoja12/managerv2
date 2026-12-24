package com.warehouse.organisationstructure.tenantconfiguration.domain.exception;

import com.warehouse.commonassets.exception.ProblemCode;
import com.warehouse.commonassets.exception.ProblemDetailsException;

public class InvalidTenantConfigurationException extends ProblemDetailsException {

    public InvalidTenantConfigurationException(final String message) {
        super(ProblemCode.INVALID_TENANT_CONFIGURATION, 400, message);
    }
}
