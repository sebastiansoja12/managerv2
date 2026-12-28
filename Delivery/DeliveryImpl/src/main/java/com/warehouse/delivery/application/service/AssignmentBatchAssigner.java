package com.warehouse.delivery.application.service;

import java.time.Clock;
import java.time.Instant;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Predicate;

import com.warehouse.commonassets.identificator.ShipmentId;
import com.warehouse.delivery.application.port.primary.result.AssignmentBatch;
import com.warehouse.delivery.application.port.secondary.DeliveryRepository;
import com.warehouse.delivery.application.port.secondary.ShipmentServicePort;
import com.warehouse.delivery.domain.event.DeliveryModified;
import com.warehouse.delivery.domain.model.CourierRoster;
import com.warehouse.delivery.domain.model.Delivery;
import com.warehouse.delivery.domain.vo.AssignmentRunSummary;
import com.warehouse.delivery.domain.vo.AwaitingCourierDelivery;
import com.warehouse.delivery.domain.vo.Courier;
import com.warehouse.delivery.domain.vo.DeliveryAssignmentCursor;
import com.warehouse.delivery.domain.vo.DeliveryCarrier;
import com.warehouse.eventoutbox.application.port.secondary.DomainEventPublisher;

public class AssignmentBatchAssigner {

    private final DeliveryRepository deliveryRepository;

    private final ShipmentServicePort shipmentServicePort;

    private final DomainEventPublisher domainEventPublisher;

    private final Clock clock;

    public AssignmentBatchAssigner(final DeliveryRepository deliveryRepository,
                                   final ShipmentServicePort shipmentServicePort,
                                   final DomainEventPublisher domainEventPublisher,
                                   final Clock clock) {
        this.deliveryRepository = deliveryRepository;
        this.shipmentServicePort = shipmentServicePort;
        this.domainEventPublisher = domainEventPublisher;
        this.clock = clock;
    }

    public AssignmentBatch assign(final List<AwaitingCourierDelivery> candidates,
                                  final DeliveryAssignmentCursor previousCursor,
                                  final int batchSize,
                                  final CourierRoster sourceRoster) {
        final CourierRoster roster = sourceRoster.copy();
        final List<AwaitingCourierDelivery> eligible = candidates.stream()
                .filter(candidate -> candidate.delivery().isAwaitingCourierAtDestination())
                .toList();
        final Map<ShipmentId, String> postalCodes = this.shipmentServicePort.findRecipientPostalCodes(eligible.stream()
                .map(candidate -> candidate.delivery().snapshot().target().shipmentId())
                .flatMap(Optional::stream)
                .toList());
        final Map<Outcome, Long> outcomes = new EnumMap<>(Outcome.class);
        eligible.forEach(candidate -> outcomes.merge(assign(candidate.delivery(), postalCodes, roster), 1L, Long::sum));
        final long notAtDepartment = candidates.stream()
                .filter(candidate -> !candidate.delivery().isInDestinationDepartment())
                .count();
        return new AssignmentBatch(new AssignmentRunSummary(candidates.size(), eligible.size(),
                outcomes.getOrDefault(Outcome.ASSIGNED, 0L), outcomes.getOrDefault(Outcome.NO_COURIER, 0L),
                notAtDepartment, outcomes.getOrDefault(Outcome.CHANGED_CONCURRENTLY, 0L),
                outcomes.getOrDefault(Outcome.NO_POSTAL_CODE, 0L), 0, 1),
                candidates.isEmpty() ? previousCursor : candidates.getLast().position(), lastEventTime(eligible),
                candidates.size() < batchSize, roster);
    }

    private Outcome assign(final Delivery delivery, final Map<ShipmentId, String> postalCodes,
                           final CourierRoster roster) {
        return delivery.snapshot().target().shipmentId()
                .map(postalCodes::get)
                .map(String::trim)
                .filter(Predicate.not(String::isEmpty))
                .map(postalCode -> roster.select(postalCode)
                        .map(courier -> assign(delivery, courier, roster))
                        .orElse(Outcome.NO_COURIER))
                .orElse(Outcome.NO_POSTAL_CODE);
    }

    private Outcome assign(final Delivery delivery, final Courier courier, final CourierRoster roster) {
        delivery.assignCourier(new DeliveryCarrier(courier.supplierId(), courier.vehicleId()));
        if (!this.deliveryRepository.assignCourier(delivery)) {
            return Outcome.CHANGED_CONCURRENTLY;
        }
        this.domainEventPublisher.publish(new DeliveryModified(delivery.snapshot(), this.clock.instant()));
        roster.registerAssignment(courier);
        return Outcome.ASSIGNED;
    }

    private Instant lastEventTime(final List<AwaitingCourierDelivery> eligible) {
        return eligible.stream()
                .map(candidate -> candidate.position().eventTime().atZone(this.clock.getZone()).toInstant())
                .max(Instant::compareTo)
                .orElse(null);
    }

    private enum Outcome {
        ASSIGNED,
        NO_COURIER,
        NO_POSTAL_CODE,
        CHANGED_CONCURRENTLY
    }
}
