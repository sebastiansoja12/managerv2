package com.warehouse.delivery.domain.service;

import com.warehouse.commonassets.identificator.DepartmentAssignmentRunId;
import com.warehouse.delivery.domain.enumeration.DepartmentAssignmentRunStatus;
import com.warehouse.delivery.domain.model.DepartmentAssignmentRun;
import com.warehouse.delivery.domain.vo.AssignmentRunSummary;
import com.warehouse.delivery.domain.vo.AssignmentWindow;
import com.warehouse.delivery.domain.vo.DepartmentAssignmentConfig;

import java.time.Clock;
import java.time.Instant;

public class DepartmentAssignmentRunFactory {

    private final Clock clock;

    public DepartmentAssignmentRunFactory(final Clock clock) {
        this.clock = clock;
    }

    public DepartmentAssignmentRun create(final DepartmentAssignmentConfig config, final AssignmentWindow window) {
        final Instant now = this.clock.instant();
        return new DepartmentAssignmentRun(DepartmentAssignmentRunId.generate(), null, config.departmentId(),
                config.dateField(), window, config.batchSize(), DepartmentAssignmentRunStatus.PENDING, null, null,
                null, 0, null, null, AssignmentRunSummary.empty(), null, now, now);
    }
}
