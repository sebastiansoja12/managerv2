package com.warehouse.organisationstructure.department.infrastructure.adapter.primary;

import java.time.Duration;
import com.warehouse.commonassets.scheduling.ScheduledJobLock;
import com.warehouse.commonassets.context.TenantContext;
import com.warehouse.commonassets.identificator.TenantId;
import com.warehouse.organisationstructure.api.TenantApiService;
import com.warehouse.organisationstructure.api.dto.TenantIdDto;
import com.warehouse.organisationstructure.department.application.port.primary.DepartmentPort;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;

public class InactiveDepartmentArchiveJob {

    private static final Logger log = LoggerFactory.getLogger(InactiveDepartmentArchiveJob.class);

    private final DepartmentPort departmentPort;

    private final TenantApiService tenantApiService;

    private final TenantContext tenantContext;
    private final ScheduledJobLock scheduledJobLock;

    public InactiveDepartmentArchiveJob(final DepartmentPort departmentPort,
                                        final TenantApiService tenantApiService,
                                        final TenantContext tenantContext,
                                        final ScheduledJobLock scheduledJobLock) {
        this.departmentPort = departmentPort;
        this.tenantApiService = tenantApiService;
        this.tenantContext = tenantContext;
        this.scheduledJobLock = scheduledJobLock;
    }

    @Scheduled(cron = "${manager.department.auto-archive.cron:0 30 2 * * *}")
    public void archiveInactiveDepartments() {
        this.scheduledJobLock.executeExclusively("organisation-inactive-department-archive",
                Duration.ofMinutes(30), Duration.ofMinutes(1), this::archiveForActiveTenants);
    }

    void archiveForActiveTenants() {
        for (final TenantIdDto tenantId : this.tenantApiService.findActiveTenants()) {
            try {
                final int archived = this.tenantContext.runAs(new TenantId(tenantId.value()),
                        this.departmentPort::archiveInactiveDepartments);
                if (archived > 0) {
                    log.info("Archived {} inactive departments of tenant {}", archived, tenantId.value());
                }
            } catch (final RuntimeException exception) {
                log.warn("Inactive departments of tenant {} were not archived: {}", tenantId.value(),
                        exception.getMessage());
            }
        }
    }
}
