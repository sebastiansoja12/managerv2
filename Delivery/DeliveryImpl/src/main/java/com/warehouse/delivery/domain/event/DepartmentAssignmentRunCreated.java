package com.warehouse.delivery.domain.event;

import java.time.Instant;

import com.warehouse.commonassets.identificator.DepartmentAssignmentRunId;
import com.warehouse.commonassets.identificator.DepartmentId;
import com.warehouse.eventoutbox.domain.model.DomainEvent;

public record DepartmentAssignmentRunCreated(DepartmentAssignmentRunId runId,
                                             DepartmentId departmentId,
                                             Instant timestamp) implements DomainEvent {

    @Override
    public Instant getTimestamp() {
        return timestamp;
    }
}
