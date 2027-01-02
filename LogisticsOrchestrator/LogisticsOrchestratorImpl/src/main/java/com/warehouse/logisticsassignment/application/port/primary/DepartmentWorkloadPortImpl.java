package com.warehouse.logisticsassignment.application.port.primary;

import com.warehouse.commonassets.identificator.DepartmentId;
import com.warehouse.logisticsassignment.application.port.secondary.DepartmentWorkloadServicePort;
import com.warehouse.logisticsassignment.application.service.DepartmentLoadCalculator;
import com.warehouse.logisticsassignment.domain.vo.DepartmentLoad;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

public class DepartmentWorkloadPortImpl implements DepartmentWorkloadPort {

    private final DepartmentWorkloadServicePort departmentWorkloadServicePort;

    private final DepartmentLoadCalculator departmentLoadCalculator;

    public DepartmentWorkloadPortImpl(final DepartmentWorkloadServicePort departmentWorkloadServicePort,
                                      final DepartmentLoadCalculator departmentLoadCalculator) {
        this.departmentWorkloadServicePort = departmentWorkloadServicePort;
        this.departmentLoadCalculator = departmentLoadCalculator;
    }

    @Override
    @Transactional(readOnly = true)
    public long countActiveDeliveries(final DepartmentId departmentId) {
        return this.departmentWorkloadServicePort.countActiveDeliveries(departmentId);
    }

    @Override
    @Transactional
    public void transferActiveDeliveries(final DepartmentId sourceDepartmentId,
                                         final DepartmentId targetDepartmentId) {
        this.departmentWorkloadServicePort.transferActiveDeliveries(sourceDepartmentId, targetDepartmentId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<DepartmentLoad> findDepartmentLoads() {
        return this.departmentLoadCalculator.loads();
    }
}
