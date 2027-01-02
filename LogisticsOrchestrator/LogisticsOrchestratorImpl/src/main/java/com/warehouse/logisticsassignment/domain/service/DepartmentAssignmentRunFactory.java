package com.warehouse.logisticsassignment.domain.service;

import com.warehouse.commonassets.identificator.DepartmentAssignmentRunId;
import com.warehouse.logisticsassignment.domain.enumeration.DepartmentAssignmentRunStatus;
import com.warehouse.logisticsassignment.domain.model.DepartmentAssignmentRun;
import com.warehouse.logisticsassignment.domain.vo.AssignmentRunSummary;
import com.warehouse.logisticsassignment.domain.vo.AssignmentWindow;
import com.warehouse.logisticsassignment.domain.vo.DepartmentAssignmentConfig;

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
