package com.warehouse.organisationstructure.subscription.domain.model;

import com.warehouse.organisationstructure.subscription.domain.enumeration.SubscriptionPlan;
import com.warehouse.organisationstructure.subscription.domain.enumeration.SubscriptionStatus;
import com.warehouse.organisationstructure.subscription.domain.exception.InvalidSubscriptionException;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.time.LocalDate;

import static com.warehouse.organisationstructure.subscription.TenantSubscriptionFixture.NOW;
import static com.warehouse.organisationstructure.subscription.TenantSubscriptionFixture.TENANT_ID;
import static com.warehouse.organisationstructure.subscription.TenantSubscriptionFixture.subscription;
import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

class TenantSubscriptionTest {

    private static final LocalDate START = LocalDate.of(2026, 10, 1);

    private static final LocalDate END = LocalDate.of(2026, 10, 31);

    private final TenantSubscription october = subscription(SubscriptionPlan.BASIC, START, END);

    @Test
    void shouldNotBeStartedBeforeStartDate() {
        assertThat(october.statusOn(START.minusDays(1))).isEqualTo(SubscriptionStatus.NOT_STARTED);
        assertThat(october.allowsAccessOn(START.minusDays(1))).isFalse();
    }

    @Test
    void shouldBeActiveFromStartDateUntilEndDateInclusive() {
        assertThat(october.statusOn(START)).isEqualTo(SubscriptionStatus.ACTIVE);
        assertThat(october.statusOn(LocalDate.of(2026, 10, 15))).isEqualTo(SubscriptionStatus.ACTIVE);
        assertThat(october.statusOn(END)).isEqualTo(SubscriptionStatus.ACTIVE);
        assertThat(october.allowsAccessOn(END)).isTrue();
    }

    @Test
    void shouldExpireTheDayAfterEndDate() {
        assertThat(october.statusOn(END.plusDays(1))).isEqualTo(SubscriptionStatus.EXPIRED);
        assertThat(october.allowsAccessOn(END.plusDays(1))).isFalse();
    }

    @Test
    void shouldAllowSingleDaySubscription() {
        final TenantSubscription singleDay = subscription(SubscriptionPlan.MINI, START, START);

        assertThat(singleDay.statusOn(START)).isEqualTo(SubscriptionStatus.ACTIVE);
        assertThat(singleDay.statusOn(START.plusDays(1))).isEqualTo(SubscriptionStatus.EXPIRED);
    }

    @Test
    void shouldChangePlanAndPeriod() {
        final TenantSubscription tenantSubscription = subscription(SubscriptionPlan.MINI, START, END);
        final Instant changedAt = NOW.plusSeconds(60);

        tenantSubscription.changePlan(SubscriptionPlan.ENTERPRISE, END.plusDays(1), END.plusYears(1), "support",
                changedAt);

        assertThat(tenantSubscription.getPlan()).isEqualTo(SubscriptionPlan.ENTERPRISE);
        assertThat(tenantSubscription.getStartDate()).isEqualTo(END.plusDays(1));
        assertThat(tenantSubscription.getEndDate()).isEqualTo(END.plusYears(1));
        assertThat(tenantSubscription.getUpdatedBy()).isEqualTo("support");
        assertThat(tenantSubscription.getUpdatedAt()).isEqualTo(changedAt);
        assertThat(tenantSubscription.getTenantId()).isEqualTo(TENANT_ID);
    }

    @Test
    void shouldKeepStateWhenChangedPeriodIsInvalid() {
        final TenantSubscription tenantSubscription = subscription(SubscriptionPlan.BASIC, START, END);

        assertThrows(InvalidSubscriptionException.class,
                () -> tenantSubscription.changePlan(SubscriptionPlan.MINI, END, START, "support", NOW));

        assertThat(tenantSubscription.getPlan()).isEqualTo(SubscriptionPlan.BASIC);
        assertThat(tenantSubscription.getStartDate()).isEqualTo(START);
        assertThat(tenantSubscription.getEndDate()).isEqualTo(END);
    }

    @Test
    void shouldRejectEndDateBeforeStartDate() {
        assertThrows(InvalidSubscriptionException.class,
                () -> TenantSubscription.assign(TENANT_ID, SubscriptionPlan.ENTERPRISE, END, START, "owner", NOW));
    }

    @Test
    void shouldRejectMissingPlan() {
        assertThrows(InvalidSubscriptionException.class,
                () -> TenantSubscription.assign(TENANT_ID, null, START, END, "owner", NOW));
    }

    @Test
    void shouldRejectMissingDates() {
        assertThrows(InvalidSubscriptionException.class,
                () -> TenantSubscription.assign(TENANT_ID, SubscriptionPlan.BASIC, null, END, "owner", NOW));
        assertThrows(InvalidSubscriptionException.class,
                () -> TenantSubscription.assign(TENANT_ID, SubscriptionPlan.BASIC, START, null, "owner", NOW));
    }
}
