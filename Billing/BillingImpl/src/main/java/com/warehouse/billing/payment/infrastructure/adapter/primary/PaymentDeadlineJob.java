package com.warehouse.billing.payment.infrastructure.adapter.primary;

import java.time.Duration;
import com.warehouse.commonassets.scheduling.ScheduledJobLock;
import com.warehouse.billing.payment.application.port.primary.PaymentPort;
import com.warehouse.commonassets.context.TenantContext;
import com.warehouse.commonassets.identificator.TenantId;
import com.warehouse.organisationstructure.api.TenantApiService;
import com.warehouse.organisationstructure.api.dto.TenantIdDto;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;

import java.time.Clock;
import java.time.Instant;

public class PaymentDeadlineJob {

    private static final Logger log = LoggerFactory.getLogger(PaymentDeadlineJob.class);

    private final PaymentPort paymentPort;

    private final TenantApiService tenantApiService;

    private final TenantContext tenantContext;

    private final Clock clock;

    private final ScheduledJobLock scheduledJobLock;

    public PaymentDeadlineJob(final PaymentPort paymentPort,
                              final TenantApiService tenantApiService,
                              final TenantContext tenantContext,
                              final Clock clock,
                              final ScheduledJobLock scheduledJobLock) {
        this.paymentPort = paymentPort;
        this.tenantApiService = tenantApiService;
        this.tenantContext = tenantContext;
        this.clock = clock;
        this.scheduledJobLock = scheduledJobLock;
    }

    @Scheduled(cron = "${billing.payment.deadline-cron:0 */15 * * * *}")
    public void expireOverduePayments() {
        this.scheduledJobLock.executeExclusively("billing-payment-deadline", Duration.ofMinutes(10),
                Duration.ofMinutes(1), this::expireForActiveTenants);
    }

    void expireForActiveTenants() {
        final Instant now = this.clock.instant();
        for (final TenantIdDto tenantId : this.tenantApiService.findActiveTenants()) {
            try {
                this.tenantContext.runAs(new TenantId(tenantId.value()),
                        () -> this.paymentPort.expireOverdue(now));
            } catch (final RuntimeException exception) {
                log.warn("Overdue payments of tenant {} were not expired: {}", tenantId.value(),
                        exception.getMessage());
            }
        }
    }
}
