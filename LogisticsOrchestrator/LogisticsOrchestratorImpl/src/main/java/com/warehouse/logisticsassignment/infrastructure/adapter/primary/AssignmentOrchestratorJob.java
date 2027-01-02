package com.warehouse.logisticsassignment.infrastructure.adapter.primary;

import com.warehouse.commonassets.context.TenantContext;
import com.warehouse.commonassets.identificator.TenantId;
import com.warehouse.logisticsassignment.application.port.primary.DepartmentAssignmentPort;
import com.warehouse.logisticsassignment.application.port.primary.result.AssignmentOrchestration;
import com.warehouse.organisationstructure.api.TenantApiService;
import com.warehouse.organisationstructure.api.dto.TenantIdDto;
import org.quartz.DisallowConcurrentExecution;
import org.quartz.JobExecutionContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.quartz.QuartzJobBean;

@DisallowConcurrentExecution
public class AssignmentOrchestratorJob extends QuartzJobBean {

    private static final Logger log = LoggerFactory.getLogger(AssignmentOrchestratorJob.class);

    private final TenantApiService tenantApiService;

    private final TenantContext tenantContext;

    private final DepartmentAssignmentPort departmentAssignmentPort;

    public AssignmentOrchestratorJob(final TenantApiService tenantApiService,
                               final TenantContext tenantContext,
                               final DepartmentAssignmentPort departmentAssignmentPort) {
        this.tenantApiService = tenantApiService;
        this.tenantContext = tenantContext;
        this.departmentAssignmentPort = departmentAssignmentPort;
    }

    @Override
    protected void executeInternal(final JobExecutionContext context) {
        for (final TenantIdDto tenant : this.tenantApiService.findActiveTenants()) {
            final TenantId tenantId = new TenantId(tenant.value());
            try {
                final AssignmentOrchestration orchestration = this.tenantContext.runAs(tenantId,
                        this.departmentAssignmentPort::orchestrate);
                if (orchestration.triggeredDepartments() > 0) {
                    log.info("Triggered courier assignment in {} departments of tenant {}",
                            orchestration.triggeredDepartments(), tenant.value());
                }
            } catch (final RuntimeException exception) {
                log.warn("Courier assignment orchestration failed for tenant {}: {}", tenant.value(),
                        exception.getMessage());
            }
        }
    }
}
