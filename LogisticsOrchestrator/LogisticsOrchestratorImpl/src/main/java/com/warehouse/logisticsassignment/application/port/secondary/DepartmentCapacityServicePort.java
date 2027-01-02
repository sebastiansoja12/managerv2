package com.warehouse.logisticsassignment.application.port.secondary;

import com.warehouse.logisticsassignment.domain.vo.DepartmentCapacity;

import java.util.List;

public interface DepartmentCapacityServicePort {

    List<DepartmentCapacity> findDepartments();
}
