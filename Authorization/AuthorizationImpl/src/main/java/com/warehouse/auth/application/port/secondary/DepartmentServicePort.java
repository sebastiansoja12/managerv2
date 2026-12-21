package com.warehouse.auth.application.port.secondary;

import com.warehouse.commonassets.identificator.DepartmentCode;
import com.warehouse.commonassets.identificator.DepartmentId;
import com.warehouse.commonassets.identificator.OperatorId;

public interface DepartmentServicePort {
    Boolean departmentExists(final DepartmentCode departmentCode);

    Boolean departmentExists(final DepartmentId departmentId, final OperatorId operatorId);

    DepartmentId getDepartmentId(final DepartmentCode departmentCode);

    DepartmentCode getDepartmentCode(final DepartmentId departmentId);
}
