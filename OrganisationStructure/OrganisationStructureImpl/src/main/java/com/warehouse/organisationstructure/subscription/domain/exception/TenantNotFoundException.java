package com.warehouse.organisationstructure.subscription.domain.exception;

import com.warehouse.commonassets.exception.ProblemCode;
import com.warehouse.commonassets.exception.ProblemDetailsException;
import com.warehouse.commonassets.identificator.TenantId;

public class TenantNotFoundException extends ProblemDetailsException {

    public TenantNotFoundException(final TenantId tenantId) {
        super(ProblemCode.TENANT_NOT_FOUND, 404, "Tenant " + tenantId + " was not found");
    }
}
