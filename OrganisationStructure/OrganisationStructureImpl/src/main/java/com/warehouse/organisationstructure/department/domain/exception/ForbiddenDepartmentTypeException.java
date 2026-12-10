package com.warehouse.organisationstructure.department.domain.exception;

import com.warehouse.commonassets.exception.ProblemCode;

public class ForbiddenDepartmentTypeException extends RestException {
  public ForbiddenDepartmentTypeException(final String message) {
    super(ProblemCode.FORBIDDEN_DEPARTMENT_TYPE, message);
  }
}
