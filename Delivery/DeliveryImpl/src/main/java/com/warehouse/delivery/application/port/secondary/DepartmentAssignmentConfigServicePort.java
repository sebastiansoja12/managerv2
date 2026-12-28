package com.warehouse.delivery.application.port.secondary;

import com.warehouse.delivery.domain.vo.DepartmentAssignmentConfig;

import java.util.List;

public interface DepartmentAssignmentConfigServicePort {

    List<DepartmentAssignmentConfig> findConfigs();
}
