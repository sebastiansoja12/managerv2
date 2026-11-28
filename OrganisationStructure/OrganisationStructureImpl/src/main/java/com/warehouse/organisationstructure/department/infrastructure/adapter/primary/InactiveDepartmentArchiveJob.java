package com.warehouse.organisationstructure.department.infrastructure.adapter.primary;

import java.time.Duration;
import com.warehouse.commonassets.scheduling.ScheduledJobLock;
import com.warehouse.commonassets.context.OperatorContext;
import com.warehouse.commonassets.identificator.OperatorId;
import com.warehouse.organisationstructure.api.OperatorApiService;
import com.warehouse.organisationstructure.api.dto.OperatorIdDto;
import com.warehouse.organisationstructure.department.application.port.primary.DepartmentPort;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;

public class InactiveDepartmentArchiveJob {

    private static final Logger log = LoggerFactory.getLogger(InactiveDepartmentArchiveJob.class);

    private final DepartmentPort departmentPort;

    private final OperatorApiService operatorApiService;

    private final OperatorContext operatorContext;
    private final ScheduledJobLock scheduledJobLock;

    public InactiveDepartmentArchiveJob(final DepartmentPort departmentPort,
                                        final OperatorApiService operatorApiService,
                                        final OperatorContext operatorContext,
                                        final ScheduledJobLock scheduledJobLock) {
        this.departmentPort = departmentPort;
        this.operatorApiService = operatorApiService;
        this.operatorContext = operatorContext;
        this.scheduledJobLock = scheduledJobLock;
    }

    @Scheduled(cron = "${manager.department.auto-archive.cron:0 30 2 * * *}")
    public void archiveInactiveDepartments() {
        this.scheduledJobLock.executeExclusively("organisation-inactive-department-archive",
                Duration.ofMinutes(30), Duration.ofMinutes(1), this::archiveForActiveOperators);
    }

    void archiveForActiveOperators() {
        for (final OperatorIdDto operatorId : this.operatorApiService.findActiveOperators()) {
            try {
                final int archived = this.operatorContext.runAs(new OperatorId(operatorId.value()),
                        this.departmentPort::archiveInactiveDepartments);
                if (archived > 0) {
                    log.info("Archived {} inactive departments of operator {}", archived, operatorId.value());
                }
            } catch (final RuntimeException exception) {
                log.warn("Inactive departments of operator {} were not archived: {}", operatorId.value(),
                        exception.getMessage());
            }
        }
    }
}
