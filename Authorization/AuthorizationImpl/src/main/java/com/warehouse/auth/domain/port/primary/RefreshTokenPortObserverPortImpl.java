package com.warehouse.auth.domain.port.primary;

import java.time.Duration;
import com.warehouse.commonassets.scheduling.ScheduledJobLock;
import com.warehouse.auth.domain.service.RefreshTokenService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;

import java.time.LocalDateTime;

public class RefreshTokenPortObserverPortImpl implements RefreshTokenPortObserverPort {

    private static final Logger log = LoggerFactory.getLogger(RefreshTokenPortObserverPortImpl.class);

    private final RefreshTokenService refreshTokenService;
    private final ScheduledJobLock scheduledJobLock;

    public RefreshTokenPortObserverPortImpl(final RefreshTokenService refreshTokenService,
                                            final ScheduledJobLock scheduledJobLock) {
        this.refreshTokenService = refreshTokenService;
        this.scheduledJobLock = scheduledJobLock;
    }

    @Override
    @Scheduled(cron = "${refreshtoken.delete}")
    public void deleteExpiredRefreshTokens() {
        final boolean executed = this.scheduledJobLock.executeExclusively("auth-expired-refresh-token-cleanup",
                Duration.ofMinutes(30), Duration.ofMinutes(1),
                () -> refreshTokenService.delete(LocalDateTime.now()));
        if (executed) {
            log.info("Expired refresh tokens successfully deleted");
        }
    }
}
