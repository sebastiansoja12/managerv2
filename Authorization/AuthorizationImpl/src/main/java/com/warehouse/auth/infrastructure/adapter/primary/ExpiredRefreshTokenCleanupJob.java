package com.warehouse.auth.infrastructure.adapter.primary;

import java.time.Duration;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;

import com.warehouse.auth.application.port.primary.RefreshTokenPortObserverPort;
import com.warehouse.commonassets.scheduling.ScheduledJobLock;

public class ExpiredRefreshTokenCleanupJob {

    private static final Logger log = LoggerFactory.getLogger(ExpiredRefreshTokenCleanupJob.class);

    private final RefreshTokenPortObserverPort refreshTokenPortObserverPort;
    private final ScheduledJobLock scheduledJobLock;

    public ExpiredRefreshTokenCleanupJob(final RefreshTokenPortObserverPort refreshTokenPortObserverPort,
                                         final ScheduledJobLock scheduledJobLock) {
        this.refreshTokenPortObserverPort = refreshTokenPortObserverPort;
        this.scheduledJobLock = scheduledJobLock;
    }

    @Scheduled(cron = "${refreshtoken.delete}")
    public void deleteExpiredRefreshTokens() {
        final boolean executed = this.scheduledJobLock.executeExclusively("auth-expired-refresh-token-cleanup",
                Duration.ofMinutes(30), Duration.ofMinutes(1),
                this.refreshTokenPortObserverPort::deleteExpiredRefreshTokens);
        if (executed) {
            log.info("Expired refresh tokens successfully deleted");
        }
    }
}
