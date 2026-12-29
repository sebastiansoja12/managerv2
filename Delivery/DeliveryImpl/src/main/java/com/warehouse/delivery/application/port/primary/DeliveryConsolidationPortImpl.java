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

import org.springframework.transaction.annotation.Transactional;

import com.warehouse.commonassets.enumeration.delivery.DeliveryCancelReason;
import com.warehouse.commonassets.identificator.DepartmentId;
import com.warehouse.commonassets.identificator.UserId;
import com.warehouse.delivery.application.service.DeliveryChangeService;
import com.warehouse.delivery.application.service.DeliveryFinder;
import com.warehouse.delivery.domain.event.DeliveryCanceled;
import com.warehouse.delivery.domain.event.DeliveryCompleted;
import com.warehouse.delivery.domain.event.DeliveryCreated;
import com.warehouse.delivery.domain.model.CreateDeliveryCommand;
import com.warehouse.delivery.domain.model.Delivery;
import com.warehouse.delivery.domain.model.DeliveryFactory;
import com.warehouse.delivery.domain.vo.DeliveryStepContext;
import com.warehouse.delivery.domain.vo.DeliveryTarget;

public class DeliveryConsolidationPortImpl implements DeliveryConsolidationPort {

    private final DeliveryFactory deliveryFactory;
    private final DeliveryFinder deliveryFinder;
    private final DeliveryChangeService deliveryChangeService;
    private final Clock clock;

    public DeliveryConsolidationPortImpl(final DeliveryFactory deliveryFactory,
                                         final DeliveryFinder deliveryFinder,
                                         final DeliveryChangeService deliveryChangeService,
                                         final Clock clock) {
        this.deliveryFactory = deliveryFactory;
        this.deliveryFinder = deliveryFinder;
        this.deliveryChangeService = deliveryChangeService;
        this.clock = clock;
    }

    @Override
    @Transactional
    public void consolidate(final CreateDeliveryCommand command, final List<DeliveryTarget> consolidatedTargets) {
        final Instant requestedAt = command.requestedAt();
        this.deliveryFinder.findLatest(command.target())
                .filter(delivery -> delivery.isOpen() || delivery.hasHandled(requestedAt))
                .ifPresentOrElse(
                        delivery -> this.deliveryChangeService.change(delivery, current ->
                                current.notifyConsolidationStarted(command.origin(), command.destination(),
                                        requestedAt), DeliveryModified::new),
                        () -> this.deliveryChangeService.save(this.deliveryFactory.create(command),
                                DeliveryCreated::new));
        consolidatedTargets.forEach(target -> this.deliveryFinder.findOpen(target)
                .ifPresent(delivery -> this.deliveryChangeService.change(delivery,
                        open -> open.notifyConsolidated(requestedAt), DeliveryCanceled::new)));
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
                .ifPresent(delivery -> this.deliveryChangeService.save(
                        this.deliveryFactory.createResumed(delivery, departmentId, userId, requestedAt),
                        DeliveryCreated::new)));
    }
}
