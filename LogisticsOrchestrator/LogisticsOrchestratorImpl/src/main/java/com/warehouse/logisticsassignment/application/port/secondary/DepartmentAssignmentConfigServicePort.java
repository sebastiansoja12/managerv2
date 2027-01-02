package com.warehouse.logisticsassignment.application.port.secondary;

import com.warehouse.logisticsassignment.domain.vo.DepartmentAssignmentConfig;

import java.util.List;

public interface DepartmentAssignmentConfigServicePort {

    List<DepartmentAssignmentConfig> findConfigs();
}
