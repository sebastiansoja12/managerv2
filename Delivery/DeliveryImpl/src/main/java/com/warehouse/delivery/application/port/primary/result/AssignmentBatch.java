package com.warehouse.delivery.application.port.primary.result;

import com.warehouse.delivery.domain.model.CourierRoster;
import com.warehouse.delivery.domain.vo.AssignmentRunSummary;
import com.warehouse.delivery.domain.vo.DeliveryAssignmentCursor;

import java.time.Instant;

public record AssignmentBatch(AssignmentRunSummary summary,
                              DeliveryAssignmentCursor nextCursor,
                              Instant maxEligibleAt,
                              boolean lastBatch,
                              CourierRoster roster) {
}
