package com.warehouse.logisticsassignment.application.service;

import com.warehouse.commonassets.identificator.ShipmentId;
import com.warehouse.logisticsassignment.application.port.primary.result.AssignmentBatch;
import com.warehouse.logisticsassignment.application.port.secondary.AssignmentCandidate;
import com.warehouse.logisticsassignment.application.port.secondary.AwaitingDeliveryServicePort;
import com.warehouse.logisticsassignment.application.port.secondary.ShipmentServicePort;
import com.warehouse.logisticsassignment.domain.model.CourierRoster;
import com.warehouse.logisticsassignment.domain.vo.AssignmentRunSummary;
import com.warehouse.logisticsassignment.domain.vo.Courier;
import com.warehouse.logisticsassignment.domain.vo.DeliveryAssignmentCursor;

import java.time.Clock;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

public class AssignmentBatchAssigner {

    private final AwaitingDeliveryServicePort awaitingDeliveryServicePort;

    private final ShipmentServicePort shipmentServicePort;

    private final Clock clock;

    public AssignmentBatchAssigner(final AwaitingDeliveryServicePort awaitingDeliveryServicePort,
                                   final ShipmentServicePort shipmentServicePort,
                                   final Clock clock) {
        this.awaitingDeliveryServicePort = awaitingDeliveryServicePort;
        this.shipmentServicePort = shipmentServicePort;
        this.clock = clock;
    }

    public AssignmentBatch assign(final List<AssignmentCandidate> candidates,
                                  final DeliveryAssignmentCursor previousCursor,
                                  final int batchSize,
                                  final CourierRoster sourceRoster) {
        final CourierRoster roster = sourceRoster.copy();
        final Map<ShipmentId, String> postalCodes = this.shipmentServicePort.findRecipientPostalCodes(candidates.stream()
                .filter(AssignmentCandidate::awaitingCourier)
                .map(AssignmentCandidate::shipmentId)
                .filter(Objects::nonNull)
                .toList());
        long eligible = 0;
        long assigned = 0;
        long noCourier = 0;
        long skippedNotAtDepartment = 0;
        long skippedConcurrent = 0;
        long invalidDestination = 0;
        Instant maxEligibleAt = null;
        for (final AssignmentCandidate candidate : candidates) {
            if (!candidate.inDestinationDepartment()) {
                skippedNotAtDepartment++;
                continue;
            }
            if (!candidate.awaitingCourier()) {
                continue;
            }
            eligible++;
            final Instant eligibleAt = candidate.position().eventTime().atZone(this.clock.getZone()).toInstant();
            maxEligibleAt = maxEligibleAt == null || eligibleAt.isAfter(maxEligibleAt) ? eligibleAt : maxEligibleAt;
            final Optional<String> postalCode = Optional.ofNullable(postalCodes.get(candidate.shipmentId()))
                    .map(String::trim)
                    .filter(code -> !code.isEmpty());
            if (postalCode.isEmpty()) {
                invalidDestination++;
                continue;
            }
            final Optional<Courier> courier = roster.select(postalCode.get());
            if (courier.isEmpty()) {
                noCourier++;
                continue;
            }
            if (!this.awaitingDeliveryServicePort.assignCourier(candidate, courier.get())) {
                skippedConcurrent++;
                continue;
            }
            roster.registerAssignment(courier.get());
            assigned++;
        }
        final DeliveryAssignmentCursor nextCursor = candidates.isEmpty() ? previousCursor
                : candidates.get(candidates.size() - 1).position();
        return new AssignmentBatch(new AssignmentRunSummary(candidates.size(), eligible, assigned, noCourier,
                skippedNotAtDepartment, skippedConcurrent, invalidDestination, 0, 1), nextCursor, maxEligibleAt,
                candidates.size() < batchSize, roster);
    }
}
