package com.warehouse.organisationstructure.department.infrastructure.adapter.secondary;

import com.warehouse.organisationstructure.department.application.port.secondary.DepartmentCapacityServicePort;
import com.warehouse.organisationstructure.department.application.port.secondary.DepartmentRepository;
import com.warehouse.organisationstructure.department.domain.model.Department;
import com.warehouse.organisationstructure.department.domain.vo.Coordinates;
import com.warehouse.organisationstructure.department.domain.vo.DepartmentCapacity;
import com.warehouse.organisationstructure.tenantconfiguration.domain.vo.DepartmentCapacityPolicy;
import com.warehouse.organisationstructure.tenantconfiguration.domain.vo.DepartmentConfigurations;
import com.warehouse.organisationstructure.tenantconfiguration.application.port.primary.TenantConfigurationPort;

import java.util.List;

public class DepartmentCapacityServiceAdapter implements DepartmentCapacityServicePort {

    private final DepartmentRepository departmentRepository;

    private final TenantConfigurationPort tenantConfigurationPort;

    public DepartmentCapacityServiceAdapter(final DepartmentRepository departmentRepository,
                                            final TenantConfigurationPort tenantConfigurationPort) {
        this.departmentRepository = departmentRepository;
        this.tenantConfigurationPort = tenantConfigurationPort;
    }

    @Override
    public List<DepartmentCapacity> findDepartments() {
        final DepartmentConfigurations configurations = this.tenantConfigurationPort.getDepartmentConfigurations();
        return this.departmentRepository.findAll().stream()
                .filter(department -> department.getDepartmentId() != null)
                .map(department -> toCapacity(department, configurations))
                .toList();
    }

    private DepartmentCapacity toCapacity(final Department department,
                                          final DepartmentConfigurations configurations) {
        final DepartmentCapacityPolicy capacityPolicy =
                configurations.forDepartment(department.getDepartmentId()).getCapacityPolicy();
        final Coordinates coordinates = department.getCoordinates();
        return new DepartmentCapacity(department.getDepartmentId(),
                department.isActive(),
                coordinates == null ? null : coordinates.lat(),
                coordinates == null ? null : coordinates.lon(),
                capacityPolicy.getDefaultDailyCapacity(),
                capacityPolicy.isRedirectOverflowToNeighbour());
    }
}
