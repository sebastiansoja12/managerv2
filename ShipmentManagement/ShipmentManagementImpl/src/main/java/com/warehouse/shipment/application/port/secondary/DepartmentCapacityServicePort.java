package com.warehouse.shipment.application.port.secondary;

import com.warehouse.shipment.domain.vo.DepartmentCapacity;

import java.util.List;

public interface DepartmentCapacityServicePort {

    List<DepartmentCapacity> findDepartments();
}
