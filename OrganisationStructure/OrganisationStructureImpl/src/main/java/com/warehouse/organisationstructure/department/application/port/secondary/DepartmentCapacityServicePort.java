package com.warehouse.organisationstructure.department.application.port.secondary;

import com.warehouse.organisationstructure.department.domain.vo.DepartmentCapacity;

import java.util.List;

public interface DepartmentCapacityServicePort {
    List<DepartmentCapacity> findDepartments();
}
