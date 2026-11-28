package com.warehouse.reroute.infrastructure.adapter.primary;

import java.time.Duration;
import com.warehouse.commonassets.scheduling.ScheduledJobLock;
import org.springframework.scheduling.annotation.Scheduled;

import com.warehouse.reroute.application.port.primary.RerouteTokenPort;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class ExpiredRerouteTokenCleanupJob {

    private static final Logger log = LoggerFactory.getLogger(ExpiredRerouteTokenCleanupJob.class);

    private final RerouteTokenPort rerouteTokenPort;
    private final ScheduledJobLock scheduledJobLock;

    public ExpiredRerouteTokenCleanupJob(final RerouteTokenPort rerouteTokenPort,
                                         final ScheduledJobLock scheduledJobLock) {
        this.rerouteTokenPort = rerouteTokenPort;
        this.scheduledJobLock = scheduledJobLock;
    }

    @Scheduled(cron = "${purge.cron.expression}")
    public void removeExpiredTokens() {
        final boolean executed = this.scheduledJobLock.executeExclusively("reroute-expired-token-cleanup",
                Duration.ofMinutes(30), Duration.ofMinutes(1), rerouteTokenPort::removeExpiredTokens);
        if (executed) {
            log.info("Expired reroute tokens have been removed");
        }
    }
}
