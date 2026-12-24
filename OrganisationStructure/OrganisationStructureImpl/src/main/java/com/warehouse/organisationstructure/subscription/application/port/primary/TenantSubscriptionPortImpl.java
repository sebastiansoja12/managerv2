package com.warehouse.organisationstructure.subscription.application.port.primary;

import com.warehouse.commonassets.identificator.TenantId;
import com.warehouse.organisationstructure.subscription.application.port.primary.command.AssignStarterSubscriptionCommand;
import com.warehouse.organisationstructure.subscription.application.port.primary.command.AssignSubscriptionCommand;
import com.warehouse.organisationstructure.subscription.application.port.primary.result.TenantSubscriptionResult;
import com.warehouse.organisationstructure.subscription.application.port.secondary.CurrentTenantServicePort;
import com.warehouse.organisationstructure.subscription.application.port.secondary.TenantServicePort;
import com.warehouse.organisationstructure.subscription.application.port.secondary.TenantSubscriptionRepository;
import com.warehouse.organisationstructure.subscription.application.port.secondary.PlatformActorServicePort;
import com.warehouse.organisationstructure.subscription.domain.enumeration.SubscriptionPlan;
import com.warehouse.organisationstructure.subscription.domain.exception.TenantNotFoundException;
import com.warehouse.organisationstructure.subscription.domain.exception.PlatformOwnerRequiredException;
import com.warehouse.organisationstructure.subscription.domain.model.TenantSubscription;
import com.warehouse.organisationstructure.subscription.domain.vo.PlatformActor;
import com.warehouse.organisationstructure.subscription.domain.vo.StarterSubscription;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.util.Optional;

public class TenantSubscriptionPortImpl implements TenantSubscriptionPort {

    private static final Logger log = LoggerFactory.getLogger(TenantSubscriptionPortImpl.class);

    private final TenantSubscriptionRepository tenantSubscriptionRepository;

    private final TenantServicePort tenantServicePort;

    private final PlatformActorServicePort platformActorServicePort;

    private final CurrentTenantServicePort currentTenantServicePort;

    private final StarterSubscription starterSubscription;

    private final Clock clock;

    public TenantSubscriptionPortImpl(final TenantSubscriptionRepository tenantSubscriptionRepository,
                                        final TenantServicePort tenantServicePort,
                                        final PlatformActorServicePort platformActorServicePort,
                                        final CurrentTenantServicePort currentTenantServicePort,
                                        final StarterSubscription starterSubscription,
                                        final Clock clock) {
        this.tenantSubscriptionRepository = tenantSubscriptionRepository;
        this.tenantServicePort = tenantServicePort;
        this.platformActorServicePort = platformActorServicePort;
        this.currentTenantServicePort = currentTenantServicePort;
        this.starterSubscription = starterSubscription;
        this.clock = clock;
    }

    @Override
    public Optional<TenantSubscriptionResult> find(final TenantId tenantId) {
        requireExistingTenant(tenantId);
        return tenantSubscriptionRepository.find(tenantId).map(this::toResult);
    }

    @Override
    public TenantSubscriptionResult assign(final AssignSubscriptionCommand command) {
        final PlatformActor actor = platformActorServicePort.currentActor()
                .filter(currentActor -> !currentActor.impersonation())
                .orElseThrow(PlatformOwnerRequiredException::new);
        requireExistingTenant(command.tenantId());
        final Instant now = Instant.now(clock);
        return tenantSubscriptionRepository.find(command.tenantId())
                .map(current -> changePlan(current, command, actor, now))
                .orElseGet(() -> assignFirstPlan(command, actor, now));
    }

    private TenantSubscriptionResult changePlan(final TenantSubscription tenantSubscription,
                                                  final AssignSubscriptionCommand command,
                                                  final PlatformActor actor,
                                                  final Instant now) {
        final SubscriptionPlan previousPlan = tenantSubscription.getPlan();
        final LocalDate previousStartDate = tenantSubscription.getStartDate();
        final LocalDate previousEndDate = tenantSubscription.getEndDate();
        tenantSubscription.changePlan(command.plan(), command.startDate(), command.endDate(), actor.username(), now);
        final TenantSubscription saved = tenantSubscriptionRepository.save(tenantSubscription);
        log.info("Subscription of tenant {} changed by platform owner {} from plan {} valid from {} to {} to plan {} "
                        + "valid from {} to {}", command.tenantId(), actor.username(), previousPlan,
                previousStartDate, previousEndDate, saved.getPlan(), saved.getStartDate(), saved.getEndDate());
        return toResult(saved);
    }

    private TenantSubscriptionResult assignFirstPlan(final AssignSubscriptionCommand command,
                                                       final PlatformActor actor,
                                                       final Instant now) {
        final TenantSubscription saved = tenantSubscriptionRepository.save(TenantSubscription.assign(
                command.tenantId(), command.plan(), command.startDate(), command.endDate(), actor.username(), now));
        log.info("Subscription plan {} valid from {} to {} assigned to tenant {} by platform owner {}",
                saved.getPlan(), saved.getStartDate(), saved.getEndDate(), command.tenantId(),
                actor.username());
        return toResult(saved);
    }

    @Override
    public Optional<TenantSubscriptionResult> findCurrent() {
        return currentTenantServicePort.currentTenantId()
                .flatMap(tenantSubscriptionRepository::find)
                .map(this::toResult);
    }

    @Override
    public boolean isCurrentAccessAllowed() {
        if (platformActorServicePort.isPlatformActorRequest()) {
            return true;
        }
        return currentTenantServicePort.currentTenantId()
                .map(tenantId -> tenantSubscriptionRepository.find(tenantId)
                        .map(tenantSubscription -> tenantSubscription.allowsAccessOn(today()))
                        .orElse(false))
                .orElse(true);
    }

    @Override
    public void assignStarter(final AssignStarterSubscriptionCommand command) {
        tenantSubscriptionRepository.find(command.tenantId()).ifPresentOrElse(
                existing -> log.info("Starter subscription skipped for tenant {} because plan {} is already assigned",
                        command.tenantId(), existing.getPlan()),
                () -> {
                    final TenantSubscription tenantSubscription = tenantSubscriptionRepository.save(
                            TenantSubscription.starter(command.tenantId(), starterSubscription,
                                    LocalDate.ofInstant(command.tenantCreatedAt(), clock.getZone()),
                                    Instant.now(clock)));
                    log.info("Starter subscription plan {} valid from {} to {} assigned to tenant {}",
                            tenantSubscription.getPlan(), tenantSubscription.getStartDate(),
                            tenantSubscription.getEndDate(), command.tenantId());
                });
    }

    private void requireExistingTenant(final TenantId tenantId) {
        if (!tenantServicePort.exists(tenantId)) {
            throw new TenantNotFoundException(tenantId);
        }
    }

    private TenantSubscriptionResult toResult(final TenantSubscription tenantSubscription) {
        return new TenantSubscriptionResult(tenantSubscription.getTenantId(), tenantSubscription.getPlan(),
                tenantSubscription.getStartDate(), tenantSubscription.getEndDate(),
                tenantSubscription.statusOn(today()), tenantSubscription.getUpdatedBy(),
                tenantSubscription.getUpdatedAt());
    }

    private LocalDate today() {
        return LocalDate.now(clock);
    }
}
