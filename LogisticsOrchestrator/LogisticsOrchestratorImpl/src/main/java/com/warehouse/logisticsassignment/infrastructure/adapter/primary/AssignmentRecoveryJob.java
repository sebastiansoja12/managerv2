package com.warehouse.logisticsassignment.infrastructure.adapter.primary;

import com.warehouse.commonassets.context.TenantContext;
import com.warehouse.commonassets.identificator.TenantId;
import com.warehouse.logisticsassignment.application.port.primary.DepartmentAssignmentPort;
import com.warehouse.organisationstructure.api.TenantApiService;
import com.warehouse.organisationstructure.api.dto.TenantIdDto;
import org.quartz.DisallowConcurrentExecution;
import org.quartz.JobExecutionContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.quartz.QuartzJobBean;

@DisallowConcurrentExecution
public class AssignmentRecoveryJob extends QuartzJobBean {

    private static final Logger log = LoggerFactory.getLogger(AssignmentRecoveryJob.class);

    private final TenantApiService tenantApiService;

    private final TenantContext tenantContext;

    private final DepartmentAssignmentPort departmentAssignmentPort;

    public AssignmentRecoveryJob(final TenantApiService tenantApiService,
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
                final int redispatched = this.tenantContext.runAs(tenantId, this.departmentAssignmentPort::recover);
                if (redispatched > 0) {
                    log.warn("Re-dispatched {} department assignment runs of tenant {}", redispatched,
                            tenant.value());
                }
            } catch (final RuntimeException exception) {
                log.warn("Courier assignment recovery failed for tenant {}: {}", tenant.value(),
                        exception.getMessage());
            }
        }
    }
}
