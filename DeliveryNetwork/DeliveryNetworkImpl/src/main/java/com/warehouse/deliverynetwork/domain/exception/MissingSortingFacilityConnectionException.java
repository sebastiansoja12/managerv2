package com.warehouse.deliverynetwork.domain.exception;

import com.warehouse.commonassets.exception.ProblemCode;
import com.warehouse.commonassets.exception.ProblemDetailsException;
import com.warehouse.commonassets.identificator.DepartmentCode;

import java.util.List;

public class MissingSortingFacilityConnectionException extends ProblemDetailsException {

    private final List<DepartmentCode> departmentCodes;

    public MissingSortingFacilityConnectionException(final List<DepartmentCode> departmentCodes) {
        super(ProblemCode.MISSING_SORTING_FACILITY_CONNECTION, 400, "Departments without a direct sorting facility connection: " + departmentCodes);
        this.departmentCodes = List.copyOf(departmentCodes);
    }

    public List<DepartmentCode> departmentCodes() {
        return this.departmentCodes;
    }
}
