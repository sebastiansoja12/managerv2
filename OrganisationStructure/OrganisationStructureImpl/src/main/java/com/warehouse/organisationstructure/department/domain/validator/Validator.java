package com.warehouse.organisationstructure.department.domain.validator;

import com.warehouse.organisationstructure.department.domain.enumeration.DepartmentType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public abstract class Validator {
    private static final Logger log = LoggerFactory.getLogger(Validator.class);

    public void validateType(final DepartmentType departmentType) {
        if (departmentType == null) {
            throw new IllegalArgumentException("Department type cannot be null");
        }
    }
}
