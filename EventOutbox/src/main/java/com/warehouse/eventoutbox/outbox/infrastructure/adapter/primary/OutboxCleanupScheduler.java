package com.warehouse.eventoutbox.outbox.infrastructure.adapter.primary;

import java.time.Duration;

import org.springframework.context.SmartLifecycle;
import org.springframework.scheduling.concurrent.ThreadPoolTaskScheduler;

import com.warehouse.eventoutbox.outbox.application.service.OutboxCleanup;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class OutboxCleanupScheduler implements SmartLifecycle {

    private static final Logger log = LoggerFactory.getLogger(OutboxCleanupScheduler.class);

    private final OutboxCleanup cleanup;
    private final Duration cleanupInterval;
    private final ThreadPoolTaskScheduler taskScheduler;

    private volatile boolean running;

    public OutboxCleanupScheduler(final OutboxCleanup cleanup, final Duration cleanupInterval) {
        this.cleanup = cleanup;
        this.cleanupInterval = cleanupInterval;
        this.taskScheduler = new ThreadPoolTaskScheduler();
        this.taskScheduler.setPoolSize(1);
        this.taskScheduler.setThreadNamePrefix("outbox-cleanup-");
    }

    @Override
    public void start() {
        this.taskScheduler.initialize();
        this.taskScheduler.scheduleWithFixedDelay(this.cleanup::deleteExpired, this.cleanupInterval);
        this.running = true;
        log.info("[outbox] cleanup started with interval {}", this.cleanupInterval);
    }

    @Override
    public void stop() {
        this.taskScheduler.shutdown();
        this.running = false;
    }

    @Override
    public boolean isRunning() {
        return this.running;
    }
}
