package com.warehouse.deliverynetwork.application.exception;

import com.warehouse.commonassets.exception.ProblemCode;
import com.warehouse.commonassets.exception.ProblemDetailsException;
import com.warehouse.commonassets.identificator.DepartmentCode;

public class DepartmentDirectoryImportMismatchException extends ProblemDetailsException {

    public DepartmentDirectoryImportMismatchException(final DepartmentCode departmentCode) {
        super(ProblemCode.DEPARTMENT_DIRECTORY_IMPORT_MISMATCH, 400, "Department type or status differs from the operator directory: " + departmentCode.getValue());
    }
}
