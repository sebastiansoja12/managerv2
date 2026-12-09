package com.warehouse.returning.infrastructure.adapter.primary;

import java.time.Duration;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;

import com.warehouse.commonassets.scheduling.ScheduledJobLock;
import com.warehouse.returning.application.port.primary.ClientReturnRequestPort;

public class ExpiredReturnRequestCodeCleanupJob {

    private static final Logger log = LoggerFactory.getLogger(ExpiredReturnRequestCodeCleanupJob.class);

    private final ClientReturnRequestPort clientReturnRequestPort;
    private final ScheduledJobLock scheduledJobLock;

    public ExpiredReturnRequestCodeCleanupJob(final ClientReturnRequestPort clientReturnRequestPort,
                                              final ScheduledJobLock scheduledJobLock) {
        this.clientReturnRequestPort = clientReturnRequestPort;
        this.scheduledJobLock = scheduledJobLock;
    }

    @Scheduled(cron = "${purge.cron.expression}")
    public void removeExpiredCodes() {
        final boolean executed = scheduledJobLock.executeExclusively("return-request-expired-code-cleanup",
                Duration.ofMinutes(30), Duration.ofMinutes(1), clientReturnRequestPort::removeExpiredCodes);
        if (executed) {
            log.info("Expired return request codes have been removed");
        }
    }
}
