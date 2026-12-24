package com.warehouse.organisationstructure.subscription.application.port.primary;

import com.warehouse.organisationstructure.subscription.InMemoryTenantSubscriptionStore;
import com.warehouse.organisationstructure.subscription.application.port.primary.command.AssignStarterSubscriptionCommand;
import com.warehouse.organisationstructure.subscription.application.port.primary.command.AssignSubscriptionCommand;
import com.warehouse.organisationstructure.subscription.application.port.primary.result.TenantSubscriptionResult;
import com.warehouse.organisationstructure.subscription.domain.enumeration.SubscriptionPlan;
import com.warehouse.organisationstructure.subscription.domain.enumeration.SubscriptionStatus;
import com.warehouse.organisationstructure.subscription.domain.exception.TenantNotFoundException;
import com.warehouse.organisationstructure.subscription.domain.exception.PlatformOwnerRequiredException;
import com.warehouse.organisationstructure.subscription.domain.model.TenantSubscription;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.time.LocalDate;
import java.util.Set;

import static com.warehouse.organisationstructure.subscription.TenantSubscriptionFixture.IMPERSONATING_PLATFORM_OWNER;
import static com.warehouse.organisationstructure.subscription.TenantSubscriptionFixture.NOW;
import static com.warehouse.organisationstructure.subscription.TenantSubscriptionFixture.TENANT_ID;
import static com.warehouse.organisationstructure.subscription.TenantSubscriptionFixture.PLATFORM_OWNER;
import static com.warehouse.organisationstructure.subscription.TenantSubscriptionFixture.STARTER_SUBSCRIPTION;
import static com.warehouse.organisationstructure.subscription.TenantSubscriptionFixture.TODAY;
import static com.warehouse.organisationstructure.subscription.TenantSubscriptionFixture.UNKNOWN_TENANT_ID;
import static com.warehouse.organisationstructure.subscription.TenantSubscriptionFixture.clockAt;
import static com.warehouse.organisationstructure.subscription.TenantSubscriptionFixture.subscription;
import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

class TenantSubscriptionPortImplTest {

    private InMemoryTenantSubscriptionStore store;

    private TenantSubscriptionPortImpl tenantSubscriptionPort;

    @BeforeEach
    void setUp() {
        store = new InMemoryTenantSubscriptionStore(Set.of(TENANT_ID));
        tenantSubscriptionPort = portAt(NOW);
    }

    @Test
    void shouldAssignPlanAndRecordPlatformOwner() {
        store.actAsPlatformActor(PLATFORM_OWNER);

        final TenantSubscriptionResult result = tenantSubscriptionPort.assign(new AssignSubscriptionCommand(
                TENANT_ID, SubscriptionPlan.BASIC, TODAY, TODAY.plusMonths(1)));

        assertThat(result.plan()).isEqualTo(SubscriptionPlan.BASIC);
        assertThat(result.status()).isEqualTo(SubscriptionStatus.ACTIVE);
        assertThat(result.updatedBy()).isEqualTo("owner");
        assertThat(result.updatedAt()).isEqualTo(NOW);
        assertThat(store.find(TENANT_ID)).isPresent();
    }

    @Test
    void shouldChangePlanAndPeriodOfExistingSubscription() {
        store.actAsPlatformActor(PLATFORM_OWNER);
        tenantSubscriptionPort.assign(new AssignSubscriptionCommand(TENANT_ID, SubscriptionPlan.MINI,
                TODAY.minusMonths(2), TODAY.minusDays(1)));

        final TenantSubscriptionResult result = tenantSubscriptionPort.assign(new AssignSubscriptionCommand(
                TENANT_ID, SubscriptionPlan.ENTERPRISE, TODAY, TODAY.plusYears(1)));

        assertThat(result.plan()).isEqualTo(SubscriptionPlan.ENTERPRISE);
        assertThat(result.endDate()).isEqualTo(TODAY.plusYears(1));
        assertThat(tenantSubscriptionPort.find(TENANT_ID))
                .map(TenantSubscriptionResult::status)
                .contains(SubscriptionStatus.ACTIVE);
    }

    @Test
    void shouldRejectAssignmentWithoutPlatformOwner() {
        assertThrows(PlatformOwnerRequiredException.class, () -> tenantSubscriptionPort.assign(
                new AssignSubscriptionCommand(TENANT_ID, SubscriptionPlan.BASIC, TODAY, TODAY)));
        assertThat(store.find(TENANT_ID)).isEmpty();
    }

    @Test
    void shouldRejectAssignmentDuringImpersonation() {
        store.actAsPlatformActor(IMPERSONATING_PLATFORM_OWNER);

        assertThrows(PlatformOwnerRequiredException.class, () -> tenantSubscriptionPort.assign(
                new AssignSubscriptionCommand(TENANT_ID, SubscriptionPlan.BASIC, TODAY, TODAY)));
        assertThat(store.find(TENANT_ID)).isEmpty();
    }

    @Test
    void shouldRejectAssignmentForUnknownTenant() {
        store.actAsPlatformActor(PLATFORM_OWNER);

        assertThrows(TenantNotFoundException.class, () -> tenantSubscriptionPort.assign(
                new AssignSubscriptionCommand(UNKNOWN_TENANT_ID, SubscriptionPlan.BASIC, TODAY, TODAY)));
        assertThrows(TenantNotFoundException.class, () -> tenantSubscriptionPort.find(UNKNOWN_TENANT_ID));
    }

    @Test
    void shouldDenyAccessWhenTenantHasNoSubscription() {
        store.actAsTenant(TENANT_ID);

        assertThat(tenantSubscriptionPort.isCurrentAccessAllowed()).isFalse();
        assertThat(tenantSubscriptionPort.findCurrent()).isEmpty();
    }

    @Test
    void shouldAllowAccessOnLastDayOfSubscription() {
        store.save(subscription(SubscriptionPlan.BASIC, TODAY.minusMonths(1), TODAY));
        store.actAsTenant(TENANT_ID);

        assertThat(tenantSubscriptionPort.isCurrentAccessAllowed()).isTrue();
    }

    @Test
    void shouldDenyAccessWhenSubscriptionExpired() {
        store.save(subscription(SubscriptionPlan.BASIC, TODAY.minusMonths(1), TODAY.minusDays(1)));
        store.actAsTenant(TENANT_ID);

        assertThat(tenantSubscriptionPort.isCurrentAccessAllowed()).isFalse();
        assertThat(tenantSubscriptionPort.findCurrent())
                .map(TenantSubscriptionResult::status)
                .contains(SubscriptionStatus.EXPIRED);
    }

    @Test
    void shouldDenyAccessWhenSubscriptionHasNotStarted() {
        store.save(subscription(SubscriptionPlan.MINI, TODAY.plusDays(1), TODAY.plusMonths(1)));
        store.actAsTenant(TENANT_ID);

        assertThat(tenantSubscriptionPort.isCurrentAccessAllowed()).isFalse();
        assertThat(tenantSubscriptionPort.findCurrent())
                .map(TenantSubscriptionResult::status)
                .contains(SubscriptionStatus.NOT_STARTED);
    }

    @Test
    void shouldEvaluateDateBoundaryInBusinessTimeZone() {
        final LocalDate endDate = LocalDate.of(2026, 10, 31);
        store.save(subscription(SubscriptionPlan.BASIC, endDate.minusMonths(1), endDate));
        store.actAsTenant(TENANT_ID);

        final boolean beforeLocalMidnight = portAt(Instant.parse("2026-10-31T22:59:00Z")).isCurrentAccessAllowed();
        final boolean afterLocalMidnight = portAt(Instant.parse("2026-10-31T23:01:00Z")).isCurrentAccessAllowed();

        assertThat(beforeLocalMidnight).isTrue();
        assertThat(afterLocalMidnight).isFalse();
    }

    @Test
    void shouldAllowPlatformActorRegardlessOfSubscription() {
        store.save(subscription(SubscriptionPlan.BASIC, TODAY.minusMonths(1), TODAY.minusDays(1)));
        store.actAsTenant(TENANT_ID);
        store.actAsPlatformActor(IMPERSONATING_PLATFORM_OWNER);

        assertThat(tenantSubscriptionPort.isCurrentAccessAllowed()).isTrue();
    }

    @Test
    void shouldAllowRequestsWithoutTenantContext() {
        assertThat(tenantSubscriptionPort.isCurrentAccessAllowed()).isTrue();
    }

    @Test
    void shouldAssignStarterPlanFromTenantCreationDayInBusinessTimeZone() {
        tenantSubscriptionPort.assignStarter(new AssignStarterSubscriptionCommand(TENANT_ID,
                Instant.parse("2026-10-18T22:30:00Z")));

        assertThat(store.find(TENANT_ID)).hasValueSatisfying(subscription -> {
            assertThat(subscription.getPlan()).isEqualTo(SubscriptionPlan.MINI);
            assertThat(subscription.getStartDate()).isEqualTo(TODAY);
            assertThat(subscription.getEndDate()).isEqualTo(TODAY.plusDays(29));
            assertThat(subscription.getUpdatedBy()).isEqualTo(TenantSubscription.STARTER_UPDATED_BY);
        });
    }

    @Test
    void shouldKeepExistingPlanWhenStarterPlanArrivesLater() {
        store.save(subscription(SubscriptionPlan.ENTERPRISE, TODAY, TODAY.plusYears(1)));

        tenantSubscriptionPort.assignStarter(new AssignStarterSubscriptionCommand(TENANT_ID, NOW));

        assertThat(store.find(TENANT_ID))
                .map(TenantSubscription::getPlan)
                .contains(SubscriptionPlan.ENTERPRISE);
    }

    private TenantSubscriptionPortImpl portAt(final Instant instant) {
        return new TenantSubscriptionPortImpl(store, store, store, store, STARTER_SUBSCRIPTION, clockAt(instant));
    }
}
