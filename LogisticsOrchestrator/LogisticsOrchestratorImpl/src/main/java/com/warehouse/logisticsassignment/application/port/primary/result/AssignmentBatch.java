package com.warehouse.logisticsassignment.application.port.primary.result;

import com.warehouse.logisticsassignment.domain.model.CourierRoster;
import com.warehouse.logisticsassignment.domain.vo.AssignmentRunSummary;
import com.warehouse.logisticsassignment.domain.vo.DeliveryAssignmentCursor;

import java.time.Instant;

public record AssignmentBatch(AssignmentRunSummary summary,
                              DeliveryAssignmentCursor nextCursor,
                              Instant maxEligibleAt,
                              boolean lastBatch,
                              CourierRoster roster) {
}
