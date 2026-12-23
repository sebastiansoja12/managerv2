package com.warehouse.deliveryreject.application.port.secondary;

import com.warehouse.commonassets.identificator.DepartmentCode;
import com.warehouse.commonassets.identificator.DepartmentId;

public interface DepartmentServicePort {
    DepartmentId findIdByCode(final DepartmentCode departmentCode);
}
