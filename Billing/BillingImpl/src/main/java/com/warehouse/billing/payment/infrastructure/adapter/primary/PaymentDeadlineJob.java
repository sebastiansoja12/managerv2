package com.warehouse.billing.payment.infrastructure.adapter.primary;

import java.time.Duration;
import com.warehouse.commonassets.scheduling.ScheduledJobLock;
import com.warehouse.billing.payment.application.port.primary.PaymentPort;
import com.warehouse.commonassets.context.OperatorContext;
import com.warehouse.commonassets.identificator.OperatorId;
import com.warehouse.organisationstructure.api.OperatorApiService;
import com.warehouse.organisationstructure.api.dto.OperatorIdDto;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;

import java.time.Clock;
import java.time.Instant;

public class PaymentDeadlineJob {

    private static final Logger log = LoggerFactory.getLogger(PaymentDeadlineJob.class);

    private final PaymentPort paymentPort;

    private final OperatorApiService operatorApiService;

    private final OperatorContext operatorContext;

    private final Clock clock;

    private final ScheduledJobLock scheduledJobLock;

    public PaymentDeadlineJob(final PaymentPort paymentPort,
                              final OperatorApiService operatorApiService,
                              final OperatorContext operatorContext,
                              final Clock clock,
                              final ScheduledJobLock scheduledJobLock) {
        this.paymentPort = paymentPort;
        this.operatorApiService = operatorApiService;
        this.operatorContext = operatorContext;
        this.clock = clock;
        this.scheduledJobLock = scheduledJobLock;
    }

    @Scheduled(cron = "${billing.payment.deadline-cron:0 */15 * * * *}")
    public void expireOverduePayments() {
        this.scheduledJobLock.executeExclusively("billing-payment-deadline", Duration.ofMinutes(10),
                Duration.ofMinutes(1), this::expireForActiveOperators);
    }

    void expireForActiveOperators() {
        final Instant now = this.clock.instant();
        for (final OperatorIdDto operatorId : this.operatorApiService.findActiveOperators()) {
            try {
                this.operatorContext.runAs(new OperatorId(operatorId.value()),
                        () -> this.paymentPort.expireOverdue(now));
            } catch (final RuntimeException exception) {
                log.warn("Overdue payments of operator {} were not expired: {}", operatorId.value(),
                        exception.getMessage());
            }
        }
    }
}
