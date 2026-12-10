package com.warehouse.organisationstructure.operatorconfiguration.domain.exception;

import com.warehouse.commonassets.exception.ProblemCode;
import com.warehouse.commonassets.exception.ProblemDetailsException;
import com.warehouse.commonassets.identificator.DepartmentId;

public class DepartmentConfigurationAccessDeniedException extends ProblemDetailsException {

    public DepartmentConfigurationAccessDeniedException(final DepartmentId departmentId) {
        super(ProblemCode.DEPARTMENT_CONFIGURATION_ACCESS_DENIED, 403, "Current user cannot change configuration of department " + departmentId.value());
    }
}
