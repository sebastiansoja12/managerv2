package com.warehouse.deliverynetwork.application.exception;

import com.warehouse.commonassets.exception.ProblemCode;
import com.warehouse.commonassets.exception.ProblemDetailsException;
import com.warehouse.commonassets.identificator.DepartmentCode;

import java.util.List;

public class IncompleteDepartmentDirectoryImportException extends ProblemDetailsException {

    public IncompleteDepartmentDirectoryImportException(final List<DepartmentCode> missingDepartmentCodes) {
        super(ProblemCode.INCOMPLETE_DEPARTMENT_DIRECTORY_IMPORT, 400, "The import does not contain all operator departments: " + missingDepartmentCodes);
    }
}
