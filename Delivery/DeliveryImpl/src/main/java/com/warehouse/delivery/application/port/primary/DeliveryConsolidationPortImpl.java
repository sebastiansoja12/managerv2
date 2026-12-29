package com.warehouse.delivery.application.port.primary;

import com.warehouse.delivery.domain.vo.DeliverySnapshot;
import com.warehouse.delivery.domain.event.DeliveryModified;
import com.warehouse.delivery.domain.event.DeliveryChanged;
import java.util.function.Consumer;
import java.util.function.BiFunction;
import java.time.Instant;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.transaction.annotation.Transactional;

import com.warehouse.commonassets.enumeration.delivery.DeliveryCancelReason;
import com.warehouse.commonassets.identificator.DepartmentId;
import com.warehouse.commonassets.identificator.UserId;
import com.warehouse.delivery.application.service.DeliveryChangeService;
import com.warehouse.delivery.application.service.DeliveryFinder;
import com.warehouse.delivery.domain.event.DeliveriesConsolidated;
import com.warehouse.delivery.domain.event.DeliveryCanceled;
import com.warehouse.delivery.domain.event.DeliveryResumed;
import com.warehouse.delivery.domain.event.DeliveryCompleted;
import com.warehouse.delivery.domain.event.DeliveryCreated;
import com.warehouse.delivery.domain.model.CreateDeliveryCommand;
import com.warehouse.delivery.domain.model.Delivery;
import com.warehouse.delivery.domain.model.DeliveryFactory;
import com.warehouse.delivery.domain.vo.DeliveryStepContext;
import com.warehouse.delivery.domain.vo.DeliveryTarget;
import com.warehouse.eventoutbox.application.port.secondary.DomainEventPublisher;

public class DeliveryConsolidationPortImpl implements DeliveryConsolidationPort {

    private final DeliveryFactory deliveryFactory;
    private final DeliveryFinder deliveryFinder;
    private final DeliveryChangeService deliveryChangeService;
    private final DomainEventPublisher domainEventPublisher;
    private final Clock clock;

    public DeliveryConsolidationPortImpl(final DeliveryFactory deliveryFactory,
                                         final DeliveryFinder deliveryFinder,
                                         final DeliveryChangeService deliveryChangeService,
                                         final DomainEventPublisher domainEventPublisher,
                                         final Clock clock) {
        this.deliveryFactory = deliveryFactory;
        this.deliveryFinder = deliveryFinder;
        this.deliveryChangeService = deliveryChangeService;
        this.domainEventPublisher = domainEventPublisher;
        this.clock = clock;
    }

    @Override
    @Transactional
    public void consolidate(final CreateDeliveryCommand command, final List<DeliveryTarget> consolidatedTargets) {
        final DeliverySnapshot consolidating = startConsolidation(command);
        final List<Delivery> deliveries = findToConsolidate(consolidatedTargets, command.requestedAt());
        deliveries.forEach(delivery -> this.deliveryChangeService.change(delivery,
                open -> open.notifyConsolidated(command.requestedAt()), DeliveryCanceled::new));
        if (!deliveries.isEmpty()) {
            this.domainEventPublisher.publish(new DeliveriesConsolidated(consolidating,
                    deliveries.stream().map(delivery -> delivery.snapshot().deliveryId()).toList(), Instant.now()));
        }
    }

    @Override
    @Transactional
    public void notifyConsolidationCanceled(final DeliveryTarget target, final DeliveryCancelReason reason,
                                            final List<DeliveryTarget> resumedTargets, final UserId userId,
                                            final Instant requestedAt) {
        finish(target, requestedAt, delivery -> delivery.notifyConsolidationCanceled(reason, requestedAt),
                DeliveryCanceled::new);
        resume(resumedTargets, null, userId, requestedAt);
    }

    @Override
    @Transactional
    public void notifyConsolidationCompleted(final DeliveryTarget target, final DepartmentId departmentId,
                                             final List<DeliveryTarget> resumedTargets, final UserId userId,
                                             final Instant requestedAt) {
        finish(target, requestedAt, delivery -> delivery.notifyDeliveredToDepartment(departmentId,
                new DeliveryStepContext(userId, null, LocalDateTime.now(this.clock)), requestedAt),
                DeliveryCompleted::new);
        resume(resumedTargets, departmentId, userId, requestedAt);
    }

    private DeliverySnapshot startConsolidation(final CreateDeliveryCommand command) {
        return this.deliveryFinder.findLatest(command.target())
                .filter(delivery -> delivery.isOpen() || delivery.hasHandled(command.requestedAt()))
                .map(delivery -> updateConsolidation(delivery, command))
                .orElseGet(() -> createConsolidation(command));
    }

    private DeliverySnapshot updateConsolidation(final Delivery delivery, final CreateDeliveryCommand command) {
        return this.deliveryChangeService.change(delivery, current -> current.notifyConsolidationStarted(
                command.origin(), command.destination(), command.requestedAt()), DeliveryModified::new);
    }

    private DeliverySnapshot createConsolidation(final CreateDeliveryCommand command) {
        return this.deliveryChangeService.save(this.deliveryFactory.create(command), DeliveryCreated::new);
    }

    private List<Delivery> findToConsolidate(final List<DeliveryTarget> targets, final Instant requestedAt) {
        return targets.stream()
                .distinct()
                .map(this.deliveryFinder::findOpen)
                .flatMap(Optional::stream)
                .filter(delivery -> !delivery.hasHandled(requestedAt))
                .toList();
    }

    private void finish(final DeliveryTarget target, final Instant requestedAt, final Consumer<Delivery> change,
                        final BiFunction<DeliverySnapshot, Instant, DeliveryChanged> event) {
        this.deliveryFinder.findOpen(target).ifPresentOrElse(
                delivery -> this.deliveryChangeService.change(delivery, change, event),
                () -> this.deliveryFinder.getLatest(target).ensureRequestHandled(requestedAt));
    }

    private void resume(final List<DeliveryTarget> targets, final DepartmentId departmentId, final UserId userId,
                        final Instant requestedAt) {
        targets.forEach(target -> this.deliveryFinder.findLatest(target)
                .filter(Delivery::isConsolidated)
                .filter(delivery -> !delivery.hasHandled(requestedAt))
                .ifPresent(delivery -> resume(delivery, departmentId, userId, requestedAt)));
    }

    private void resume(final Delivery consolidated, final DepartmentId departmentId, final UserId userId,
                        final Instant requestedAt) {
        final DeliverySnapshot resumed = this.deliveryChangeService.save(
                this.deliveryFactory.createResumed(consolidated, departmentId, userId, requestedAt),
                DeliveryCreated::new);
        this.domainEventPublisher.publish(new DeliveryResumed(resumed, consolidated.snapshot().deliveryId(),
                Instant.now()));
    }
}
