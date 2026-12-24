package com.warehouse.logisticsdelivery.infrastructure.adapter.primary;

import com.warehouse.commonassets.context.TenantContext;
import com.warehouse.commonassets.identificator.TenantId;
import com.warehouse.logisticsdelivery.api.DepartmentAssignmentApiService;
import com.warehouse.logisticsdelivery.api.dto.AssignmentOrchestrationDto;
import com.warehouse.logisticsdelivery.api.dto.DepartmentAssignmentRunDto;
import com.warehouse.logisticsdelivery.application.port.primary.DepartmentAssignmentPort;
import com.warehouse.logisticsdelivery.application.port.primary.result.AssignmentOrchestration;
import com.warehouse.logisticsdelivery.infrastructure.adapter.primary.mapper.DepartmentAssignmentRunApiMapper;

import java.util.List;

public class DepartmentAssignmentApiServiceAdapter implements DepartmentAssignmentApiService {

    private final DepartmentAssignmentPort departmentAssignmentPort;

    private final TenantContext tenantContext;

    private final DepartmentAssignmentRunApiMapper mapper;

    public DepartmentAssignmentApiServiceAdapter(final DepartmentAssignmentPort departmentAssignmentPort,
                                                 final TenantContext tenantContext,
                                                 final DepartmentAssignmentRunApiMapper mapper) {
        this.departmentAssignmentPort = departmentAssignmentPort;
        this.tenantContext = tenantContext;
        this.mapper = mapper;
    }

    @Override
    public AssignmentOrchestrationDto orchestrate(final TenantId tenantId) {
        final AssignmentOrchestration orchestration = this.tenantContext.runAs(tenantId,
                this.departmentAssignmentPort::orchestrate);
        return new AssignmentOrchestrationDto(orchestration.configuredDepartments(),
                orchestration.triggeredDepartments());
    }

    @Override
    public int recover(final TenantId tenantId) {
        return this.tenantContext.runAs(tenantId, this.departmentAssignmentPort::recover);
    }

    @Override
    public int cleanup(final TenantId tenantId) {
        return this.tenantContext.runAs(tenantId, this.departmentAssignmentPort::cleanup);
    }

    @Override
    public List<DepartmentAssignmentRunDto> findLatestRuns(final TenantId tenantId, final int limit) {
        return this.tenantContext.runAs(tenantId, () -> this.departmentAssignmentPort.findLatestRuns(limit))
                .stream()
                .map(this.mapper::toDto)
                .toList();
    }
}
